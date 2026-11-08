package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, Stage, Wall, WallKind, RuleDefn, TokenDefn}
import prosiak.generator.frontend.ast.defn.Xform._


object Pass01_Preprocess:
  def run(root: Root): Root !! LogFx =
    `do`:
      val root1 = mergeWalls(root)
      val root2 = splitRulesAndTokens(root1).!
      val root3 = root2.mapStagesEff(inferTargets).!
      root3


  //// Merge Walls of the same kind
  private def mergeWalls(root: Root): Root =
    val m = root.walls
      .groupMapReduce(_.kind)(_.lines)(_ ++ _)
      .map { case (k, v) => k -> Wall(k, v) }
    def empty(k: WallKind) = Wall(k, Vector())
    val newWalls = WallKind.all.map(k => m.get(k).getOrElse(empty(k)))
    root.copy(walls = newWalls)


  private def splitRulesAndTokens(root: Root): Root !! LogFx =
    `do`:
      val rules1 = root.lexicalStage.allDefns.collect { case x: RuleDefn => x }
      val tokens1 = root.lexicalStage.allDefns.collect { case x: TokenDefn => x }
      val rules2 = root.syntacticalStage.allDefns.collect { case x: RuleDefn => x }
      val tokens2 = root.syntacticalStage.allDefns.collect { case x: TokenDefn => x }
      root.copy(
        tokens = tokens1 ++ tokens2,
        lexicalStage = root.lexicalStage.copy(rules = rules1, allDefns = Vector()),
        syntacticalStage = root.syntacticalStage.copy(rules = rules2, allDefns = Vector()),
      )


  //// If no explicit targets is declared, take the first rule
  private def inferTargets(stage: Stage): Stage !! LogFx =
    `do`:
      if stage.targets.nonEmpty then
        stage
      else
        stage.rules.headOption match
          case Some(rule1) =>
            val rule2 = rule1.copy(isTarget = true)
            stage.mapRules(rule => if rule == rule1 then rule2 else rule)
          case None =>
            Error.EmptyStage(stage.kind).log.!
            stage
