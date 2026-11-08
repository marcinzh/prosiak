package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{ReaderEffect, LazyMemoizerEffect}
import prosiak.generator.middle.larry.automaton.RawLR.{Table, Target, State, Item}


object Pass4_Annotate:
  def run(table: Table, lookaheads: Lookaheads): Table =
    remakeTable(table)
    .handleWith(Env.handler(lookaheads))
    .run

  private case object Memo extends LazyMemoizerEffect[State, State]
  private case object Env extends ReaderEffect[Lookaheads]
  private type Memo = Memo.type
  private type Env = Env.type

  private def remakeTable(table: Table): Table !! Env =
    `do`:
      val newTargets = table.targets.mapEff(remakeTarget).!
      val newStates = table.states.mapEff(remakeState).!
      new Table(newTargets, newStates)
    .handleWith(Memo.handler(remakeState_Impl))

  private def remakeTarget(target: Target): Target !! (Memo & Env) =
    `do`:
      val newState = remakeState(target.state).!
      Target(target.nont, newState)
    
  private def remakeState(state: State) = Memo.memo(state)

  private def remakeState_Impl(state: State) =
    `do`:
      val newItems = state.items.mapEff(remakeItem).!
      val newTransitions =
        for (symb, nextState) <- state.transitions yield
          val newNextState = remakeState(nextState).!
          (symb, newNextState)
      new State(newItems, newTransitions)

  private def remakeItem(item: Item): Item !! Env =
    `do`:
      val lookaheads = Env.ask.!.apply(item)
      new Item(item.dot, lookaheads)
