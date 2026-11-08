package prosiak.generator.middle.larry.dot
import turbolift.bindless._
import turbolift.effects.DependencyGraph
import prosiak.generator.middle.larry.grammar.{CFG, NonTerminal}


final class Nullable(
  val dots: Set[Dot],
  val nonts: Set[NonTerminal],
)


object Nullable:
  def make(cfg: CFG, dotKit: DotKit): Nullable =
    val m = compute(cfg, dotKit)
    new Nullable(
      dots = m.iterator.collect { case (x: Dot, true) => x }.toSet,
      nonts = m.iterator.collect { case (x: NonTerminal, true) => x }.toSet,
    )

  private case object Fx extends DependencyGraph[Dot | NonTerminal, Boolean]

  private def compute(cfg: CFG, dotKit: DotKit): Map[Dot | NonTerminal, Boolean] =
    `do`:
      for nont <- cfg.nonTerminals do
        Fx.reduce(nont, dotKit.firstDotsOfNont(nont))(_ || _).!

      for dot <- dotKit.allDots do
        dot.nextSymbDotOpt match
          case Some((nont: NonTerminal, dot2)) => Fx.binary(dot, nont, dot2)(_ && _).!
          case None => Fx.const(dot, true).!
          case _ => Fx.const(dot, false).!

    .handleWith(Fx.handlers.local(false).justState)
    .run
