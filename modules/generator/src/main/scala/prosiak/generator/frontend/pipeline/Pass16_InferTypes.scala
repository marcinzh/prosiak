package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{ReaderEffect, WriterEffectG, DependencyGraph}
import turbolift.typeclass.AccumZero
import prosiak.generator.common.infra.{LogFx, Warning, Invalid}
import prosiak.generator.frontend.ast.defn._
import prosiak.generator.frontend.ast.expr._
import prosiak.generator.frontend.ast.action._
import prosiak.generator.frontend.ast.defn.Xform._
import prosiak.generator.frontend.typ.{Type, TypeCtor, HasType}


object Pass16_InferTypes:
  def run(root: Root): Root !! LogFx =
    `do`:
      val typeMap = doInferTypes(root).!
      val typeMap2 = forceExplicitTypes(root, typeMap).!
      val root2 = annotate(root, typeMap2)
      reportUninferred(root2).!
      validateTargets(root2).!
      root2


  private final case class EnvData(root: Root, stage: Stage)

  private case object Env extends ReaderEffect[EnvData]
  private case object Graph extends DependencyGraph[HasType, Type]
  private type Env = Env.type
  private type Graph = Graph.type

  private def doInferTypes(root: Root): Map[HasType, Type] !! Any =
    `do`:
      for tok <- root.tokens do
        Graph.const(tok, tok.typeSpec.getOrElse(Type.Void)).!

      for stage <- root.stages do
        `do`:
          for rule <- stage.rules do
            rule.typeSpec match
              case Some(t) => Graph.const(rule, t).!
              case None =>
                if stage.kind.isLexical && rule.isTarget then
                  Graph.const(rule, Type.Void).!
                else
                  Graph.identity(rule, rule.rhs).!
            visitExpr(rule.rhs, rule).!
        .handleWith(Env.handler(EnvData(root, stage))).!
    .handleWith(Graph.handlers.local(Type.Bottom).justState)
    .map(_.withDefaultValue(Type.Bottom))


  private def visitExpr(expr: Expr, parent: HasType): Unit !! (Graph & Env) =
    val dsl = Graph.at(expr)
    import dsl._
    `do`:
      for arg <- expr.args do
        visitExpr(arg, expr).!

      expr match
        case Eof() | Epsilon() | Not(_) | Decapture(_) =>
          const(Type.Void).!

        case StrLit(_) =>
          if Env.ask.!.stage.kind.isLexical then
            const(Type.String).!
          else
            const(Type.Void).!

        case Wildcard() | CharSet(_) =>
          if Env.ask.!.stage.kind.isLexical then
            const(Type.Char).!
          else
            const(Type.Void).!

        case expr @ SymRef.Plain(name) =>
          if expr.isCapturable then
            identity(Env.ask.!.stage.rulesByName(name)).!
          else
            const(Type.Void).!

        case expr @ SymRef.Hashtag(name) =>
          if expr.isCapturable && Env.ask.!.stage.kind.isSyntactical then
            identity(Env.ask.!.root.tokensByName(name)).!
          else
            const(Type.Void).!

        case CaptureSlice(_) => const(Type.String).!

        case Or(args) => variadic(args)(TypeCtor.allSameOrElseTop).!
        case And(args) => variadic(args)(TypeCtor.allSameOrElseTop).!

        case Opt(arg) => unary(arg)(TypeCtor.option).!
        case RepSep(arg, _) => unary(arg)(TypeCtor.list).!

        case JuxArrow(args, action) =>
          action.getTransformers.headOption match
            case None => const(Type.Void).!
            case Some(tr) => tr match
              case Transformer.Discard => const(Type.Void).!
              case Transformer.Select(i) => identity(args(i)).!
              case Transformer.Tuplify(is) => variadic(is.map(args(_)))(TypeCtor.tuple).!
              case Transformer.Invoke(_) => identity(parent).!

        case _ => Invalid()


  //--------------------

  private case object TypeAccum extends WriterEffectG[Map, HasType, Type]
  private type TypeAccum = TypeAccum.type

  private def forceExplicitTypes(root: Root, typeMap: Map[HasType, Type]): Map[HasType, Type] !! LogFx =
    `do`:
      val typeMap2 =
        `do`:
          for stage <- root.stages do
            for rule <- stage.rules do
              rule.typeSpec match
                case None => ()
                case Some(explicitType) =>
                  def loop(expr: Expr): Unit !! (LogFx & TypeAccum) =
                    `do`:
                      typeMap(expr) match
                        case Type.Bottom => TypeAccum.tell((expr, explicitType)).!
                        case inferredType =>
                          if inferredType != explicitType && explicitType != Type.Top then
                            Warning.TypeCheckFailure(rule.name, explicitType, inferredType, expr.srcLoc).log.!
                      val moreExprs = expr match
                        case Or(args) => args
                        case And(args) => args
                        case _ => Vector()
                      moreExprs.foreachEff(loop).!
                  loop(rule.rhs).!
        .handleWith(TypeAccum.handler(using AccumZero.forCollisionlessMap).justState).!
      //// entries in lhs overridden by rhs
      typeMap ++ typeMap2


  //--------------------


  private def annotate(root: Root, typeMap: Map[HasType, Type]): Root =
    root.copy(
      tokens = root.tokens.map: ht =>
        ht.copy(typ = typeMap(ht))
    )
    .mapStages: stage =>
      stage.mapRules: rule =>
        rule.copy(
          typ = typeMap(rule),
          rhs = deepCopyWithType(typeMap)(rule.rhs)
        )

  private def deepCopyWithType(f: HasType => Type)(expr: Expr): Expr =
    val typ2 = f(expr)
    val args2 = expr.args.map(deepCopyWithType(f))
    expr.copyWithArgs(args2).copyWithType(typ2)


  private def reportUninferred(root: Root): Unit !! LogFx =
    `do`:
      for stage <- root.stages do
        for rule <- stage.rules do
          if rule.typeSpec == None then
            rule.typ match
              case Type.Top | Type.Bottom => Warning.UninferredType(rule.name, rule.srcLoc).log.!
              case _ => ()
          rule.deepExprIter.forsomeEff:
            case JuxArrow(args, action) =>
              `do`:
                val usedSet = action.usedArgs
                for (arg, index) <- args.zipWithIndex do
                  if arg.typ == Type.Void && usedSet.contains(index) then
                    Warning.CapturedVoid(rule.name, index, rule.srcLoc).log.!

          .!

  private def validateTargets(root: Root): Unit !! LogFx =
    `do`:
      for rule <- root.lexicalStage.rules; if rule.isTarget do
        def loop(expr: Expr): Unit !! LogFx =
          `do`:
            expr.typ match
              case Type.Void => ()
              case t => Warning.TargetMustBeVoid(rule.name, t, expr.srcLoc).log.!
            val moreExprs = expr match
              case Or(args) => args
              case And(args) => args
              case _ => Vector()
            moreExprs.foreachEff(loop).!
        loop(rule.rhs).!
