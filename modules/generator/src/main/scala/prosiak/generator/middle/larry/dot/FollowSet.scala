package prosiak.generator.middle.larry.dot
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.middle.larry.grammar.{CFG, NonTerminal, Terminal}


type FollowSet = Map[NonTerminal, Set[Terminal]]


object FollowSet:
  private case object Fx extends MonoidalDependencyGraph[NonTerminal, Set[Terminal]]

  def make(cfg: CFG, dotKit: DotKit, nullable: Nullable, firstSet: FirstSet): FollowSet =
    import cfg.codec
    `do`:
      for nont <- cfg.targets do
        Fx.incomingConst(nont, Set(Terminal.Eof)).!
      
      for
        dot <- dotKit.allDots
        (nt, nextDot) <- dot.nextNontDotOpt.toVector
      do
        Fx.incomingConst(nt, firstSet.dots(nextDot)).!
        if nextDot.isLast || nullable.dots(nextDot) then
          Fx.incoming(nt, dot.rule.lhs).!

    .handleWith(Fx.handlers.local.justState)
    .run
