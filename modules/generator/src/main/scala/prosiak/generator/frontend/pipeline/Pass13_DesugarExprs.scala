package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{ReaderEffect, WriterEffectK}
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{ConfigFx, LogFx, Error, Invalid}
import prosiak.generator.frontend.ast.defn.{Root, Stage, StageKind, RuleDefn}
import prosiak.generator.frontend.ast.defn.Xform._
import prosiak.generator.frontend.ast.expr._
import prosiak.generator.frontend.ast.expr.BaseExpr.{Nullary, Unary, Binary, Variadic}
import prosiak.generator.frontend.ast.action.{Action, Emitter, Transformer}


object Pass13_DesugarExprs:
  def run(root: Root): Root !! (LogFx & ConfigFx) =
    root.mapStagesEff: stage =>
      stage.mapRulesEff: rule =>
        rule.mapExprEff: expr => 
          desugarExpr(expr)
        .handleWith(EnvRule.handler(rule))
      .handleWith(EnvStage.handler(stage))
    .handleWith(EnvRoot.handler(root))
    .handleWith(EnvDecaptured.handler(false))


  private case object EnvRoot extends ReaderEffect[Root]
  private case object EnvStage extends ReaderEffect[Stage]
  private case object EnvRule extends ReaderEffect[RuleDefn] //@#@TEMP to make error messages meaningful until we have SrcLoc working
  private case object EnvDecaptured extends ReaderEffect[Boolean]
  private case object ErrorAccum extends WriterEffectK[Vector, Unit !! LogFx]
  private type EnvRoot = EnvRoot.type
  private type EnvStage = EnvStage.type
  private type EnvRule = EnvRule.type
  private type EnvDecaptured = EnvDecaptured.type
  private type Fx = LogFx & ConfigFx & EnvRoot & EnvStage & EnvRule & EnvDecaptured


  private def desugarExpr(expr: Expr): Expr !! Fx = 
    `do`:
      expr match
        //// Unifies 3 operators: Juxtaposition, Arrow and Lookahead into special cases of one: JuxArr
        case x @ (Jux(_) | Lookahead(_, _)) => desugarJuxArr(splitLookahead(x), None, expr.srcLoc).!
        case Arrow(x, a) => desugarJuxArr(splitLookahead(x), Some(a), expr.srcLoc).!

        //// Decapture all-uppercase symbols, which by convention are expected to be of `Void` type.
        case x @ SymRef(_) if !x.isCapturable => decaptureLeaf(x).!

        //// Replace `Rep` with trivial `RepSep`.
        //// `Sep` cannot exist other then as a param for `Rep`
        case expr @ Rep(arg) =>
          val (arg2, sep) = desugarExpr(arg).! match
            case Sep(arg2, sep) => (arg2, sep)
            case arg2 => (arg2, Epsilon(arg2.srcLoc))
          RepSep(arg2, sep, expr.times, expr.srcLoc)

        //// Replace `%keyword` with `Or` of string literals
        case Keywords() => desugarKeywords(expr.srcLoc).!

        //// Avoid redundant decaptures to declutter pretty-printing
        case expr @ Decapture(arg) =>
          if EnvDecaptured.ask.! then
            desugarExpr(arg).!
          else
            expr.copyWithArg(EnvDecaptured.localPut(true)(desugarExpr(arg)).!)

        case x: Nullary => x
        case x: Unary => x.copyWithArg(desugarExpr(x.arg).!)
        case x: Binary => (desugarExpr(x.lhs) *! desugarExpr(x.rhs)).map2(x.copyWithArg).!
        case x: Variadic => x.args.mapParEff(desugarExpr).map(x.copyWithArgs).!
        case _ => Invalid()


  private def splitLookahead(expr: Expr): (Vector[Expr], Vector[Expr]) = 
    expr match
      case Jux(as) => (as, Vector())
      case Lookahead(Jux(as), Jux(bs)) => (as, bs)
      case Lookahead(Jux(as), b) => (as, Vector(b))
      case Lookahead(a, Jux(bs)) => (Vector(a), bs)
      case Lookahead(a, b) => (Vector(a), Vector(b))
      case a => (Vector(a), Vector())


  private def desugarKeywords(sl: SrcLoc): Expr !! Fx =
    `do`:
      val root = EnvRoot.ask.!
      val caseSensitive = ConfigFx.ask.!.caseSensitiveKeywords
      val explicitlyEmitted =
        root.lexicalStage.deepExprIter.collect:
          case expr @ Arrow(_, act) => act.getEmitters.collect:
            case Emitter.Keyword(x) => x
        .flatten.toSet
      //@#@THOV make it Config-urable?
      //// Make keywords explicitly emitted with `%keyword` *action* not matched by `%keyword` *expression*
      val implicitlyEmitted = root.keywords.filterNot(explicitlyEmitted.contains)
      if implicitlyEmitted.isEmpty then
        Epsilon(sl)
      else
        val jars = implicitlyEmitted.map: keyword =>
          val s = StrLit(keyword, caseSensitive, sl)
          val d = Decapture(s, sl)
          JuxArrow(Vector(d), Action(Emitter.Keyword(keyword)), sl)
        Or(jars, sl)


  private def decaptureLeaf(expr: Expr): Expr !! Fx =
    `do`:
      if EnvDecaptured.ask.! then
        expr
      else
        Decapture(expr, expr.srcLoc)


  //// Avoid redundant decaptures to declutter pretty-printing
  private def decaptureAlreadyDesugared(expr: Expr): Expr =
    expr match
      case Decapture(_) => expr
      case _ => Decapture(expr, expr.srcLoc)

  //----- Jux + Arrow -----

  //// Used to replace `Jux`, `Arrow` & `Lookahead` with unified `JuxArr`
  private def desugarJuxArr(splitArgs: (Vector[Expr], Vector[Expr]), actionOpt: Option[Action], sl: SrcLoc): Expr !! Fx =
    `do`:
      val (argsBeforeSplit, argsAfterSplit) = splitArgs
      val args1 = (argsBeforeSplit ++ argsAfterSplit).mapEff(desugarExpr).!
      val (args2, action) = actionOpt match
        case None => makeDefaultAction(args1).!
        case Some(action0) =>
          val action1 = absolutize(args1, action0, sl).!
          val args2 = desugarImplicitDecaptures(args1, action1).!
          val action2 = action1.copy(lookaheadSize = argsAfterSplit.size)
          (args2, action2)
      JuxArrow(args2, action, sl)


  //// Free juxtaposition (not being LHS of an arrow) gets wrapped in an explicit Arrow, where 
  //// the action creates a tuple of `args`
  private def makeDefaultAction(args: Vector[Expr]): (Vector[Expr], Action) !! (EnvStage & ConfigFx) =
    case object ArgAccum extends WriterEffectK[Vector, Int]
    `do`:
      //// `args` already desugared
      val (args2, captures) =
        (args.zipWithIndex).mapEff: (arg, idx) =>
          `do`:
            if isCapturable(arg).! then 
              ArgAccum.tell(idx).!
              arg
            else
              decaptureAlreadyDesugared(arg)
        .handleWith(ArgAccum.handler).!
      val action = Action(Transformer.Tuplify(captures))
      (args2, action)


  private def absolutize(args: Vector[Expr], action: Action, sl: SrcLoc): Action !! Fx =
    case object ArgAccum extends WriterEffectK[Vector, Int]
    `do`:
      val usedArgs = action.usedArgs
      if usedArgs.isEmpty then
        action
      else
        val capturables = args.mapEff(isCapturable).!.zipWithIndex.collect { case (true, i) => i }

        //// Must validate indices BEFORE remapping them
        {
          val index = usedArgs.max
          val count = capturables.size
          if !(index < count) then
            Error.ParamOutOfBounds(EnvRule.ask.!.name, index, count, sl).log.!
        }

        val remapper = capturables.zipWithIndex.map(_.swap).toMap.withDefaultValue(-1)
        action.modArgs(remapper)


  //// Decaptures args which are not referenced in the action.
  private def applyImplicitDecaptures(args: Vector[Expr], actionOpt: Option[Action]): Vector[Expr] !! (EnvStage & ConfigFx) =
    //// Assumes `args` are already desugared
    `do`:
      val allUsed = !actionOpt.isDefined
      val usedSet = actionOpt.map(_.usedArgs).getOrElse(Set())
      for (arg, idx) <- args.zipWithIndex yield
        if (allUsed || usedSet.contains(idx)) && isCapturable(arg).! then 
          arg
        else
          decaptureAlreadyDesugared(arg)


  private def desugarImplicitDecaptures(args: Vector[Expr], action: Action): Vector[Expr] !! Fx =
    val usedSet = action.usedArgs
    //// Assumes `args` are already desugared
    `do`:
      (args.zipWithIndex).mapEff: (arg, idx) =>
        `do`:
          if usedSet.contains(idx) && isCapturable(arg).! then 
            arg
          else
            decaptureAlreadyDesugared(arg)
      .!


  //// Implements the convention: unary operation applied to a decaptured expr (e.g. `WHITE*`) is also decaptured
  private def isCapturable(expr: Expr): Boolean !! (EnvStage & ConfigFx) =
    `do`:
      //// Assumes `expr` is already desugared
      //// Assumes uppercase SymRef & Hashtag already handled (wrapped in Decapture)
      expr match
        case Eof() | Epsilon() | Decapture(_) => false
        case StrLit(_) | CharSet(_) =>
          if EnvStage.ask.!.kind.isLexical then
            !ConfigFx.ask.!.skipLiteralsInLexis
          else
            !ConfigFx.ask.!.skipLiteralsInSyntax
        case RepSep(x, Epsilon()) => isCapturable(x).!
        case Opt(x) => isCapturable(x).!
        case Not(x) => isCapturable(x).!
        case _ => true
