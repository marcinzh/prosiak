package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.ReaderEffect
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root,  StageKind, RuleDefn}
import prosiak.generator.frontend.ast.expr.{SymRef, Arrow}
import prosiak.generator.frontend.ast.action.{Action, Jump}


object Pass02_DetectUndefined:
  def run(root: Root): Unit !! LogFx =
    val definedHashtags =
      val lex = root.lexicalStage
      val explicitHashtags = root.tokens.map(_.name).toSet
      val implicitHashtags = lex.rules.filter(_.isHashtag).map(_.name).toSet
      val emittedHashtags =
        lex.deepExprIter.collect { case Arrow(_, Action.HasHashtagEmits(xs)) => xs }
        .flatten.toSet
      explicitHashtags | implicitHashtags | emittedHashtags

    root.stages.foreachParEff: stage =>
      stage.rules.foreachParEff(visitRule)
      .handleWith(R.handler(Env(
        stageKind = stage.kind,
        definedRules = stage.rules.map(_.name).toSet,
        definedHashtags = definedHashtags,
        definedTargets = stage.targets.map(_.name).toSet,
      )))

  private final case class Env(
    stageKind: StageKind,
    definedRules: Set[String],
    definedHashtags: Set[String],
    definedTargets: Set[String],
  )

  private case object R extends ReaderEffect[Env]
  private type Fx = LogFx & R.type

  private def visitRule(rule: RuleDefn): Unit !! Fx =
    rule.deepExprIter.forsomeEff:
      case x @ SymRef.Plain(_) => checkIfRuleIsDefined(x.name, x.srcLoc)
      case x @ Arrow(_, act) => act.getJumps.forsomeEff:
        case Jump.GoTo(s) => checkIfJumpTargetIsDefined(s, x.srcLoc)
        case Jump.GoSub(s) => checkIfJumpTargetIsDefined(s, x.srcLoc)

  private def checkIfRuleIsDefined(name: String, sl: SrcLoc): Unit !! Fx =
    `do`:
      if !R.ask.!.definedRules.contains(name) then
        Error.UndefinedRule(name, R.ask.!.stageKind, sl).log.!

  //@#@THOV unused, handled by overly(?) permissive inference
  private def checkIfHashtagIsDefined(name: String, sl: SrcLoc): Unit !! Fx =
    `do`:
      if !R.ask.!.definedHashtags.contains(name) then
        Error.UndefinedToken(name, sl).log.!

  private def checkIfJumpTargetIsDefined(name: String, sl: SrcLoc): Unit !! Fx =
    val stuff =
      `do`:
        if !R.ask.!.definedTargets.contains(name) then
          Error.InvalidJumpTarget(name, sl).log.!
    checkIfRuleIsDefined(name, sl) &&! stuff
