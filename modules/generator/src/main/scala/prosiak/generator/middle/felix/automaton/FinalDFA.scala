package prosiak.generator.middle.felix.automaton
import prosiak.generator.common.data.character.CharClassCodec
import prosiak.generator.middle.felix.vmachine.Register


object FinalDFA:
  final case class Table(
    states: Vector[State],
    actions: Vector[Action],
    registers: Vector[Register],
    codec: CharClassCodec,
  ):
    def dump = Dump(this)

  final case class State(transitions: Vector[Transition])

  final case class Transition(to: Int, action: Int)

  export prosiak.generator.middle.felix.automaton.Action
