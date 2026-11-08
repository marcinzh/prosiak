package prosiak.generator.middle.felix.pipeline
import scala.util.chaining._
import prosiak.generator.common.data.character.CharClassCodec
import prosiak.generator.middle.felix.vmachine.{Register, InputInstruction}
import prosiak.generator.middle.felix.automaton.{RawDFA, FinalDFA}


object Pass4_Tabulate:
  def run(oldTable: RawDFA.Table, codec: CharClassCodec, registers: Vector[Register]): FinalDFA.Table =
    val allStates = reorderStates(oldTable)
    val allActions = reorderActions(oldTable)
    val stateToIndex = allStates.zipWithIndex.toMap
    val actionToIndex = allActions.zipWithIndex.toMap

    val newStates = allStates.map: s => 
      (for
        t <- s.transitions
        to = stateToIndex(t.to)
        ac = actionToIndex(t.action)
        on <- codec.encoder(t.on)
        t2 = FinalDFA.Transition(to, ac)
      yield (on, t2))
      .sortBy(_._1)
      .map(_._2)
      .pipe(FinalDFA.State(_))

    FinalDFA.Table(
      states = newStates,
      actions = allActions,
      codec = codec,
      registers = registers,
    )


  private def reorderStates(oldTable: RawDFA.Table): Vector[RawDFA.State] =
    val starts = oldTable.targets.map(_.start)
    val recoveries = oldTable.targets.map(_.recovery)
    val halt = oldTable.halt
    val allSpecials = (starts ++ recoveries :+ halt).toSet
    val allPlains = oldTable.states.filterNot(allSpecials.contains)
    starts ++ allPlains ++ recoveries :+ halt


  private def reorderActions(oldTable: RawDFA.Table): Vector[RawDFA.Action] =
    val uniqueActions = 
      (for
        s <- oldTable.states
        t <- s.transitions
      yield t.action)
      .distinct

    val commonActions =
      val a = RawDFA.Action(InputInstruction.Proceed)
      val b = RawDFA.Action(InputInstruction.Nop)
      Vector(a, b)
    val otherActions =
      val xs = commonActions.toSet
      uniqueActions.filterNot(xs.contains)
    val commonActionsUsed =
      val xs = uniqueActions.toSet
      commonActions.filter(xs.contains)
    commonActionsUsed ++ otherActions
