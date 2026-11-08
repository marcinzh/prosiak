package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.LazyMemoizerEffect
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.middle.larry.grammar._
import prosiak.generator.middle.larry.automaton.RawLR.{Table => Table1, Target => Target1, State => State1}
import prosiak.generator.middle.larry.automaton.AmbiguousLR.{Table => Table2, Target => Target2, State => State2}
import prosiak.generator.middle.larry.automaton.AmbiguousLR.{Action, AmbigAction, Shift, Reduce}


object Pass5_Ambiguous:
  def run(table: Table1): Table2 =
    `do`:
      val newStates = table.states.mapEff(remakeState).!
      val newTargets = table.targets.mapEff(remakeTarget).!
      new Table2(newStates, newTargets)
    .handleWith(Memo.handler(remakeState_Impl))
    .run

  private case object Memo extends LazyMemoizerEffect[State1, State2]
  private type Fx = Memo.type

  private def remakeTarget(target: Target1): Target2 !! Fx =
    `do`:
      val newState = remakeState(target.state).!
      new Target2(target.nont, newState)
   
  private def remakeState(s: State1) = Memo.memo(s)

  private def remakeState_Impl(s: State1) =
    `do`:
      val actions = makeActions(s).!
      val gotos = makeGotos(s).!
      new State2(s.items, actions, gotos)

  private def makeActions(s: State1): Map[Terminal, AmbigAction] !! Fx =
    `do`:
      val reduces = makeReduces(s)
      val shifts = makeShifts(s).!
      val allTermis = shifts.keySet | reduces.keySet
      allTermis.iterator.map(t => t -> AmbigAction(shifts.get(t), reduces(t))).toMapSafe

  private def makeReduces(s: State1): Map[Terminal, Vector[Reduce]] =
    (for
      i <- s.items
      d = i.dot
      if d.isLast && !d.isAugmented
      t <- i.lookahead
    yield t -> Reduce(d.rule))
    .groupMap(_._1)(_._2)
    .withDefaultValue(Vector[Reduce]())

  private def makeShifts(s: State1): Map[Terminal, Shift] !! Fx =
    `do`:
      s.transitions.iterator.collectEff:
        case (t: Terminal, s2) => remakeState(s2).map(x => t -> Shift(x))
      .!.toMapSafe

  private def makeGotos(s: State1): Map[NonTerminal, () => State2] !! Fx =
    `do`:
      s.transitions.iterator.collectEff:
        case (nt: NonTerminal, s2) => remakeState(s2).map(nt -> _)
      .!.toMapSafe
