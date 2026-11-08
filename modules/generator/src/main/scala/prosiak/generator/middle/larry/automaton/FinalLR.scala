package prosiak.generator.middle.larry.automaton
import prosiak.generator.middle.larry.grammar.{NonTerminal, Terminal}
import prosiak.generator.middle.larry.vmachine.Instruction


object FinalLR:
  final case class Table(
    targets: Vector[Target],
    states: Vector[State],
    reductions: Vector[Reduction],
    // terminalCodec: TerminalCodec,
  )

  //// let i := ActionIndex
  //// if i = 0 then Error
  //// if i > 0 then Shift, state index = i - 1
  //// if i < 0 then Reduce, reduction index = -i - 1

  final case class State(
     actions: Vector[ActionIndex], //// Indexed by TerminalIndex
     gotos: Vector[StateIndex], //// Indexed by NonTerminalIndex
  )

  final case class Target(
    nonTerminal: NonTerminalIndex, 
    start: StateIndex,
    // accept: StateIndex,
  )

  final case class Reduction(
    nonTerminal: NonTerminalIndex, 
    popCount: Int, 
    ins: Instruction,
  )

  opaque type StateIndex = Int
  opaque type ReductionIndex = Int
  opaque type ActionIndex = Int
  opaque type TerminalIndex = Int
  opaque type NonTerminalIndex = Int

  object StateIndex:
    def wrap(i: Int): StateIndex = i
    extension (thiz: StateIndex)
      def unwrap: Int = thiz

  object ReductionIndex:
    def wrap(i: Int): ReductionIndex = i
    extension (thiz: ReductionIndex)
      def unwrap: Int = thiz

  object TerminalIndex:
    def wrap(i: Int): TerminalIndex = i
    extension (thiz: TerminalIndex)
      def unwrap: Int = thiz

  object NonTerminalIndex:
    def wrap(i: Int): NonTerminalIndex = i
    extension (thiz: NonTerminalIndex)
      def unwrap: Int = thiz

  object ActionIndex:
    def wrap(i: Int): ActionIndex = i
    def makeShift(i: StateIndex): ActionIndex = i + 1
    def makeReduction(i: ReductionIndex): ActionIndex = -i - 1
    extension (thiz: ActionIndex)
      def unwrap: Int = thiz
      def isShift = thiz > 0
      def isReduction = thiz < 0
      def asShift: StateIndex = { require(isShift); thiz - 1}
      def asReduction: ReductionIndex = { require(isReduction); -thiz - 1 }
