package prosiak.generator.middle.larry.grammar
import prosiak.generator.frontend.typ.Type


enum NonTerminal:
  case Original(name: String)
  case Cloned(original: Original, serno: Int)
  case Augmented(original: Original)

  override def toString =
    this match
      case Original(s) => s
      case Cloned(p, n) => s"${p.name}#$n"
      case Augmented(p) => s"TARGET-${p.name}"

  def toOriginal: Original =
    this match
      case p @ Original(_) => p
      case Cloned(p, n) => p
      case Augmented(p) => p

  def isAugmented: Boolean =
    this match
      case Augmented(_) => true
      case _ => false


object NonTerminal:
  def makeAllOriginals(names: Vector[String]): Vector[NonTerminal] =
    names.map(NonTerminal.Original(_))
