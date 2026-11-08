package prosiak.generator.middle.felix.automaton
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.Rx //// for debug only


object RawDFA:
  final class Table(
    val states: Vector[State],
    val targets: Vector[Target],
    val haltThunk: () => State,
  ):
    def halt: State = haltThunk()
    def dump = Dump(this)


  final class Target(
    startThunk: () => State,
    recoveryThunk: () => State,
  ):
    def start: State = startThunk()
    def recovery: State = recoveryThunk()


  final class State(
    val transitions: Vector[Transition],
    val source: Option[Rx], //// for debug only
  )

  final class Transition(
    val on: FuzzyChar, 
    val action: Action,
    toThunk: () => State,
  ):
    def to: State = toThunk()


  export prosiak.generator.middle.felix.automaton.Action
