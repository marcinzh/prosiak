package prosiak.generator.middle.larry.automaton
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.middle.larry.grammar.{NonTerminal, Terminal, Rule}
import prosiak.generator.middle.larry.dot.{Dot}


object AmbiguousLR:
  final class Table(
    stateThunks: Vector[() => State],
    val targets: Vector[Target],
  ):
    lazy val states: Vector[State] = stateThunks.map(_())
    def hasConflicts: Boolean = states.exists(_.hasConflicts)
    def dump = Dump(this)


  final class Target(
    val nont: NonTerminal,
    val stateThunk: () => State,
  ):
    def state: State = stateThunk()


  final class State(
    val items: Vector[Item],
    val ambigActions: Map[Terminal, AmbigAction],
    val gotoThunks: Map[NonTerminal, () => State]
  ):
    lazy val gotos: Map[NonTerminal, State] = gotoThunks.mapValuesFix(_())
    lazy val actions: Map[Terminal, Action] = ambigActions.mapValuesFix(_.disambiguate)
    def isAccept = ambigActions.isEmpty
    def hasConflicts = conflicts.nonEmpty
    def conflicts = ambigActions.filter(_._2.hasConflicts)


  type Item = RawLR.Item

  final case class AmbigAction(mayShift: Option[Shift], reduces: Vector[Reduce]):
    val disambiguate: Action = mayShift.getOrElse(reduces.head)
    def hasConflicts: Boolean = mayShift.size + reduces.size > 1
    def all: Vector[Action] = mayShift.toVector ++ reduces

  sealed trait Action

  final class Shift(stateThunk: () => State) extends Action:
    def state = stateThunk()

  object Shift:
    def unapply(sh: Shift) = Some(sh.state)

  final case class Reduce(rule: Rule) extends Action
