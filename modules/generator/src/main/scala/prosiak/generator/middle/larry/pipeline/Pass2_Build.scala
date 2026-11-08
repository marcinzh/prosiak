package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{WriterEffectK, LazyMemoizerEffect}
import prosiak.generator.middle.larry.grammar.{CFG, Symb, NonTerminal}
import prosiak.generator.middle.larry.dot.{Dot, DotKit, ClosureLR0}
import prosiak.generator.middle.larry.automaton.RawLR.{Table, Target, State, Item}


object Pass2_Build:
  def run(cfg: CFG): (Table, DotKit) =
    val dotKit = DotKit.make(cfg.rules)
    val closureMaker = ClosureLR0.make(dotKit)
    val table = makeTable(cfg.targets, dotKit, closureMaker)
    (table, dotKit)


  private case object Sink extends WriterEffectK[Vector, () => State]
  private case object Memo extends LazyMemoizerEffect[Set[Dot], State]
  private type Fx = Memo.type & Sink.type


  private def makeTable(targets: Vector[NonTerminal], dotKit: DotKit, closureMaker: ClosureLR0): Table =
    `do`:
      for nont <- targets yield
        val Vector(targetDot) = dotKit.firstDotsOfNont(nont)
        val initialKernel = Set(targetDot)
        val initialStateThunk = makeState(initialKernel).!
        new Target(nont, initialStateThunk)
    .handleWith(Memo.handler(makeState_Impl(closureMaker)(_)))
    .handleWith(Sink.handler)
    .map(new Table(_, _))
    .run


  private def makeState(kernel: Set[Dot]) = Memo.memo(kernel)

  private def makeState_Impl(closureMaker: ClosureLR0)(kernel: Set[Dot]) =
    val allDots: Set[Dot] = closureMaker(kernel)

    val makeTransitions: Vector[(Symb, () => State)] !! Fx =
      allDots.flatMap(_.nextSymbDotOpt)
      .groupMap(_._1)(_._2).iterator
      .mapEff: (symb, dots) =>
        val newKernel = dots.toSet
        Memo.memo(newKernel)
        .map((symb, _))

    `do`:
      val selfThunk = makeState(kernel).!
      Sink.tell(selfThunk).!
      val transitionThunks = makeTransitions.!
      new State(
        items = allDots.iterator.map(new Item(_, Set())).toVector.sortBy(_.dot.index),
        transitionThunks = transitionThunks,
      )
