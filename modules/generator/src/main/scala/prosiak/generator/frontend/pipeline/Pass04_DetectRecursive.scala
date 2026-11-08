package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, Stage, RuleDefn}
import prosiak.generator.frontend.ast.expr.SymRef


object Pass04_DetectRecursive:
  def run(root: Root): Unit !! LogFx =
    visitStage(root.lexicalStage)

  private case object Graph extends MonoidalDependencyGraph[RuleDefn, Set[RuleDefn]]
  private type Graph = Graph.type

  private def visitStage(stage: Stage): Unit !! LogFx =
    `do`:
      val dependencyMap =
        `do`:
          for rule <- stage.rules do
            visitRule(stage, rule).!
        .handleWith(Graph.handlers.local.justState)
        .!
      val badRules = dependencyMap.collect { case (r, rs) if rs.contains(r) => r }
      for r <- badRules do
        Error.RecursiveRule(r.name, r.srcLoc).log.!

  private def visitRule(stage: Stage, rule: RuleDefn): Unit !! Graph =
    `do`:
      Graph.outgoingConst(rule, Set(rule)).!
      val referencedRules = rule.deepExprIter.collect { case SymRef(name) => stage.rulesByName(name) }
      Graph.incomings(rule, referencedRules).!
