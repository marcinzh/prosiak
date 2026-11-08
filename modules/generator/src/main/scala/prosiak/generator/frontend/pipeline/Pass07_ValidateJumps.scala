package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{LogFx, Error, Warning}
import prosiak.generator.frontend.ast.defn.{Root, Stage}
import prosiak.generator.frontend.ast.expr.Arrow
import prosiak.generator.frontend.ast.action.{Action, ActionFrag, Jump}


object Pass07_ValidateJumps:
  def run(root: Root): Unit !! LogFx =
    detectInvalidTargets(root.lexicalStage) &!
    detectUnusedTargets(root.lexicalStage)

  private def detectInvalidTargets(stage: Stage): Unit !! LogFx =
    def check(name: String, sl: SrcLoc) =
      `do`:
        if !stage.rulesByName(name).isTarget then
          Error.InvalidJumpTarget(name, sl).log.!

    stage.deepExprIter.forsomeEff:
      case x @ Arrow(_, Action(xs, _)) => xs.forsomeEff:
        case ActionFrag.JustJump(Jump.GoTo(s)) => check(s, x.srcLoc)
        case ActionFrag.JustJump(Jump.GoSub(s)) => check(s, x.srcLoc)


  private def detectUnusedTargets(stage: Stage): Unit !! LogFx =
    `do`:
      val usedTargets =
        stage.deepExprIter.flatMap:
          case x @ Arrow(_, Action(xs, _)) => xs.collect:
            case ActionFrag.JustJump(Jump.GoTo(s)) => s
            case ActionFrag.JustJump(Jump.GoSub(s)) => s
          case _ => Vector()
        .toSet
        .map(stage.rulesByName)

      for rule <- stage.targets.tail do
        if !usedTargets.contains(rule) then
          Warning.UnusedTarget(rule.name, rule.srcLoc).log.!
