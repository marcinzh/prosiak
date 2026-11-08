package prosiak.generator.middle.larry.grammar
import prosiak.generator.middle.larry.vmachine.Instruction


type Symb = Terminal | NonTerminal


final class Rule(
  val lhs: NonTerminal,
  val rhs: Vector[Symb],
  val ins: Instruction = Instruction.Pass,
):
  def size = rhs.size
  def isEmpty = rhs.isEmpty
  def nonEmpty = rhs.nonEmpty
  def isAugmented = lhs.isAugmented
  def rhsToString = if rhs.isEmpty then "()" else rhs.mkString(" ")
  override def toString = s"$lhs = $rhsToString [$ins]"
  def toStringNoIns = s"$lhs = $rhsToString"
