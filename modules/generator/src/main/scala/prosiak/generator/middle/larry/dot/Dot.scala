package prosiak.generator.middle.larry.dot
import prosiak.generator.middle.larry.grammar.{Rule, Symb, NonTerminal}


class Dot private[dot] (
  val index: Int,
  val position: Int,
  val rule: Rule,
  val nextDotOpt: Option[Dot],
):
  val nextSymbOpt: Option[Symb] = rule.rhs.lift(position)
  def nextNontOpt: Option[NonTerminal] = nextSymbOpt.collect { case nont: NonTerminal => nont }
  def nextSymbDotOpt: Option[(Symb, Dot)] = for { dot <- nextDotOpt; symb <- nextSymbOpt } yield (symb, dot)
  def nextNontDotOpt: Option[(NonTerminal, Dot)] = for { dot <- nextDotOpt; nont <- nextNontOpt } yield (nont, dot)

  def isFirst = position == 0
  def isLast = position == rule.rhs.size
  def isAugmented = rule.isAugmented

  override def toString = s"${rule.lhs} = ${rhsToString}"

  def lhsToString = rule.lhs.toString
  def rhsToString =
    val (l, r) = rule.rhs.splitAt(position)
    (l ++ Vector(".") ++ r).mkString(" ")
