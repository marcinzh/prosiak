package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.common.infra.{LogFx, Warning}
import prosiak.generator.frontend.ast.defn.{Root, Stage, RuleDefn}
import prosiak.generator.frontend.ast.expr.{SymRef, Arrow}
import prosiak.generator.frontend.ast.action.{Action, ActionFrag, Jump}
import prosiak.generator.frontend.ast.defn.Xform._


object Pass08_TreeShake:
  def run(root: Root): Root !! LogFx =
    root.mapStagesEff(visitStage)

  private case object Graph extends MonoidalDependencyGraph[RuleDefn, Set[RuleDefn]]
  private type Graph = Graph.type

  private def visitStage(stage: Stage): Stage !! LogFx =
    `do`:
      val targets = if stage.kind.isLexical then stage.targets.take(1) else stage.targets

      val reachabilityMap =
        `do`:
          for rule <- stage.targets do
            Graph.incomingConst(rule, Set(rule)).!
          for rule <- stage.rules do
            val names = findRuleNamesReferencedFrom(rule, stage.kind.isLexical)
            for name <- names do
              val rule2 = stage.rulesByName(name)
              Graph.outgoing(rule, rule2).!
        .handleWith(Graph.handlers.local.justState).!

      val (reachable, unreachable) = stage.rules.partition(reachabilityMap.contains)
      for rule <- unreachable do
        Warning.UnusedRule(rule.name, rule.srcLoc).log.!
      stage.copy(rules = reachable)


  private def findRuleNamesReferencedFrom(rule: RuleDefn, isLexical: Boolean): Set[String] =
    rule.deepExprIter.collect:
      case SymRef.Plain(x) => Vector(x)
      case SymRef.Hashtag(x) => if isLexical then Vector(x) else Vector()
      case Arrow(_, Action(xs, _)) => xs.collect:
        case ActionFrag.JustJump(Jump.GoTo(s)) => s
        case ActionFrag.JustJump(Jump.GoSub(s)) => s
    .flatten.toSet
