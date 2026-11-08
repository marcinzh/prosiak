package prosiak.generator.middle.larry.dot
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.middle.larry.grammar.NonTerminal


type ClosureLR0 = Set[Dot] => Set[Dot]


object ClosureLR0:
  def make(dotKit: DotKit): ClosureLR0 =
    val m = forNonts(dotKit)
    forDots(dotKit, m)

  private def forDots(dotKit: DotKit, forNonts: Map[NonTerminal, Set[NonTerminal]])(kernelDots: Set[Dot]): Set[Dot] =
    val closedNonts: Set[NonTerminal] = kernelDots.flatMap(_.nextNontOpt).flatMap(forNonts)
    val closedDots: Iterator[Dot] = closedNonts.iterator.flatMap(dotKit.firstDotsOfNont(_))
    kernelDots ++ closedDots


  private case object Fx extends MonoidalDependencyGraph[NonTerminal, Set[NonTerminal]]
  
  private def forNonts(dotKit: DotKit): Map[NonTerminal, Set[NonTerminal]] =
    `do`:
      for (nont, dots) <- dotKit.firstDotsOfNont do
        Fx.incomingConst(nont, Set(nont)).!
        Fx.incomings(nont, dots.flatMap(_.nextNontOpt)).!
    .handleWith(Fx.handlers.local.justState)
    .run
