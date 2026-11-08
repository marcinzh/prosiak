package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.Writer
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, Defn, RuleDefn}


object Pass03_DetectAmbiguous:
  def run(root: Root): Unit !! LogFx =
    doHashtags(root) &!
    doStages(root)

  private def doStages(root: Root): Unit !! LogFx =
    root.stages.foreachParEff: stage =>
      `do`:
        val ambiguousNames = stage.rules.groupBy(_.name).filter(_._2.size > 1).map(_._1).toSet
        val ambiguousRules = stage.rules.filter(rule => ambiguousNames.contains(rule.name))
        for rule <- skipFirstOccurences(ambiguousRules).! do
          Error.RuleAlreadyExists(rule.name, stage.kind, rule.srcLoc).log.!

  private def doHashtags(root: Root): Unit !! LogFx =
    `do`:
      val ambiguousNames = root.tokens.groupBy(_.name).filter(_._2.size > 1).map(_._1).toSet
      val ambiguousTokens = root.tokens.filter(defn => ambiguousNames.contains(defn.name))
      for defn <- skipFirstOccurences(ambiguousTokens).! do
        Error.TokenAlreadyExists(defn.name, defn.srcLoc).log.!

  private def skipFirstOccurences[T <: Defn](defns: Vector[T]): Vector[T] !! Any =
    defns.foldLeftEff(Set[String]()):
      case (acc, defn) =>
        `do`:
          if acc.contains(defn.name) then
            Writer.tell(Vector(defn)).!
            acc
          else
            acc + defn.name
    .handleWith(Writer.handlers.local[Vector[T]].justState)

