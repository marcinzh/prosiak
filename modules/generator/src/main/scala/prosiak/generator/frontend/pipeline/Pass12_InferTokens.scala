package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.WriterEffectK
import prosiak.generator.common.infra.{LogFx, Error, Warning}
import prosiak.generator.frontend.ast.defn.{Root, RuleDefn, TokenDefn, TypeSpec}
import prosiak.generator.frontend.ast.expr.{SymRef, StrLit, Arrow, Keywords}
import prosiak.generator.frontend.ast.action.{Action, Emitter, Code}
import prosiak.generator.frontend.typ.Type


object Pass12_InferTokens:
  def run(root: Root): Root !! LogFx =
    `do`:
      val (actuallyUsedKeywords, root2) = (detectUselessKeywords(root) *! doHashtags(root)).!
      root2.copy(keywords = actuallyUsedKeywords)

  //@#@TODO use more precise SrcLoc: e.g. from frag, instead of from expr

  private def detectUselessKeywords(root: Root): Vector[String] !! LogFx =
    `do`:
      val emitted =
        root.lexicalStage.deepExprIter
        .collect { case Arrow(_, Action.HasKeywordEmits(xs)) => xs.iterator }
        .flatten.toSet
      val consumed =
        root.syntacticalStage.deepExprIter
        .collect { case StrLit(x) => x }
        .toSet

      {
        val useless = emitted -- consumed
        for expr <- root.lexicalStage.deepExpr do
          expr match
            case expr @ Arrow(_, act) =>
              for frag <- act.getEmitters do
                frag match
                  case Emitter.Keyword(x) if useless.contains(x) =>
                    Warning.UnusedKeyword(x, expr.srcLoc).log.!
                  case _ => ()
            case _ => ()
      }

      {
        //// Existence of `%keyword` matcher makes the check needless
        if !root.lexicalStage.deepExprIter.exists(_.isInstanceOf[Keywords]) then
          val useless = consumed -- emitted
          for expr <- root.syntacticalStage.deepExpr do
            expr match
              case expr @ StrLit(x) if useless.contains(x) =>
                Warning.UnemittedKeyword(x, expr.srcLoc).log.!
              case _ => ()
      }

      (emitted | consumed).toVector.sorted


  private case object TokenAccum extends WriterEffectK[Vector, TokenDefn]
  private type TokenAccum = TokenAccum.type


  private def doHashtags(root: Root): Root !! LogFx =
    `do`:
      val root2 = inferHashtagsFromRulesLhs(root).!
      val root3 = inferHashtagsFromEmitters(root2).!
      (inferHashtagsFromConsumed(root3) &<! detectUselessHashtags(root3)).!


  private def inferHashtagsFromRulesLhs(root: Root): Root !! LogFx =
    //// from:
    ////   #foo : ${type} = expr
    //// infer:
    ////   %token #foo : ${type}
    //// 
    //// from:
    ////   #foo = expr
    //// infer:
    ////   %token #foo
    //// 
    //// If `%token foo` already exists, verify if has the same type as rule `#foo`
    `do`:
      val (newRules, newHashtags) =
        root.lexicalStage.rules.mapParEff: rule =>
          `do`:
            if rule.isHashtag then
              root.tokensByName.get(rule.name) match
                case None => TokenAccum.tell(TokenDefn(rule.name, rule.typeSpec, rule.srcLoc)).!
                case Some(tok) =>
                  if tok.typeSpec != rule.typeSpec then
                    Error.TokenSemanticMismatch1(rule.name, rule.srcLoc).log.!
              rule.copy(typeSpec = TypeSpec(Type.Void))
            else
              rule
        .handleWith(TokenAccum.handler).!
      root.copy(
        tokens = root.tokens ++ newHashtags,
        lexicalStage = root.lexicalStage.copy(rules = newRules)
      )


  private def inferHashtagsFromEmitters(root: Root): Root !! LogFx =
    //// from:
    ////   rule = expr -> %emit #FOO
    //// infer:
    ////   %token #FOO
    //// 
    //// If `%token foo` already exists, verify if has no type
    `do`:
      val newHashtags =
        root.lexicalStage.deepExprIter.forsomeEff:
          case expr @ Arrow(_, act) => act.getEmitters.forsomeEff:
            case Emitter.Hashtag(name, mc) =>
              `do`:
                root.tokensByName.get(name) match
                  case Some(tok) =>
                    if tok.typeSpec.isDefined != mc.isDefined then
                      Error.TokenSemanticMismatch2(name, expr.srcLoc).log.!
                  case None =>
                    if mc.isDefined then
                      Error.TokenEmittedWithSemVal(name, expr.srcLoc).log.!
                    else                
                      TokenAccum.tell(TokenDefn(name, None, expr.srcLoc)).!
        .handleWith(TokenAccum.handler.justState).!
      root.copy(tokens = root.tokens ++ newHashtags.distinctBy(_.name))


  private def inferHashtagsFromConsumed(root: Root): Root !! LogFx =
    //// from:
    ////   rule = #FOO
    //// infer:
    ////   %token #FOO
    //// 
    //// If `%token foo` already exists, verify if has no type
    `do`:
      val newHashtags =
        root.syntacticalStage.deepExprIter.forsomeEff:
          case hashtag @ SymRef.Hashtag(name) =>
            `do`:
              root.tokensByName.get(name) match
                case None =>
                  if hashtag.isCapturable then
                    Error.TokenConsumedWithSemVal(name, hashtag.srcLoc).log.!
                  else
                    TokenAccum.tell(TokenDefn(name, None, hashtag.srcLoc)).!
                case Some(tok) =>
                  if tok.typeSpec.isDefined != hashtag.isCapturable then
                    Error.TokenSemanticMismatch3(name, hashtag.srcLoc).log.!
        .handleWith(TokenAccum.handler.justState).!
      root.copy(tokens = root.tokens ++ newHashtags.distinctBy(_.name))


  private def detectUselessHashtags(root: Root): Unit !! LogFx =
    `do`:
      val consumed =
        root.syntacticalStage.deepExprIter
        .collect { case SymRef.Hashtag(x) => x }
        .toSet
      val emitted =
        root.lexicalStage.deepExprIter
        .collect { case Arrow(_, Action.HasHashtagEmits(xs)) => xs.iterator }
        .flatten.toSet

      {
        val useless = emitted -- consumed
        for expr <- root.lexicalStage.deepExpr do
          expr match
            case expr @ Arrow(_, act) =>
              for frag <- act.getEmitters do
                frag match
                  case Emitter.Hashtag(x, _) if useless.contains(x) =>
                    Warning.UnusedToken(x, expr.srcLoc).log.!
                  case _ => ()
            case _ => ()
      }

      {
        val useless = consumed -- emitted
        for expr <- root.syntacticalStage.deepExpr do
          expr match
            case expr @ SymRef.Hashtag(x) if useless.contains(x) =>
              Warning.UnemittedToken(x, expr.srcLoc).log.!
            case _ => ()
      }
