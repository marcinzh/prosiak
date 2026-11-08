package prosiak.generator.middle.larry.automaton
import prosiak.generator.middle.larry.grammar.{Symb, NonTerminal, Terminal}
import prosiak.generator.middle.larry.dot.Dot


object RawLR:
  final class Table(
    val targets: Vector[Target],
    stateThunks: Vector[() => State],
  ):
    lazy val states: Vector[State] = stateThunks.map(_())
    def dump = Dump(this)


  final class Target(
    val nont: NonTerminal,
    stateThunk: () => State,
  ):
    def state: State = stateThunk()


  final class State(
    val items: Vector[Item],
    transitionThunks: Vector[(Symb, () => State)],
  ):
    lazy val transitions: Vector[(Symb, State)] = transitionThunks.map { case (a, b) => (a, b()) }

  final class Item(
    val dot: Dot,
    val lookahead: Set[Terminal],
  )
