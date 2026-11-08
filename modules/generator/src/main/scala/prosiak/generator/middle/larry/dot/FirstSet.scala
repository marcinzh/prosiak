package prosiak.generator.middle.larry.dot
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.middle.larry.grammar.{CFG, NonTerminal, Terminal}


final class FirstSet(
  val dots: Map[Dot, Set[Terminal]],
  val nonts: Map[NonTerminal, Set[Terminal]],
)


object FirstSet:
  def make(cfg: CFG, dotKit: DotKit, nullable: Nullable): FirstSet =
    val m = compute(cfg, dotKit, nullable)
    new FirstSet(
      dots = m.collect { case (dot: Dot, ts) => (dot, ts) },
      nonts = m.collect { case (nt: NonTerminal, ts) => (nt, ts) },
    )

  private case object Fx extends MonoidalDependencyGraph[Dot | NonTerminal, Set[Terminal]]
  
  private def compute(cfg: CFG, dotKit: DotKit, nullable: Nullable): Map[Dot | NonTerminal, Set[Terminal]] =
    import cfg.codec
    `do`:
      for
        nont <- cfg.nonTerminals
        dot <- dotKit.firstDotsOfNont(nont)
      do
        Fx.incoming(nont, dot).!

      for dot <- dotKit.allDots do
        Fx.empty(dot).!
        for (symb, dot2) <- dot.nextSymbDotOpt.toVector do
          symb match
            case termi: Terminal => Fx.incomingConst(dot, Set(termi)).!
            case nont: NonTerminal =>
              Fx.incoming(dot, nont).!
              if nullable.nonts.contains(nont) then
                Fx.incoming(dot, dot2).!

    .handleWith(Fx.handlers.local.justState)
    .run
