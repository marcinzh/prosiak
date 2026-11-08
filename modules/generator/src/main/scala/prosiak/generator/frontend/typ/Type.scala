package prosiak.generator.frontend.typ
import scala.collection.immutable.SortedSet
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.{HasPrecedence, OrderedEnum}
import scala.{Option => ScalaOption}

private type ScalaString = scala.Predef.String


//// `Int` and `Long` aren't useful in parser source, but they are
//// included here because of lazyness: `Type` is reused for `Register` types.
enum Type extends HasPrecedence[Type] with OrderedEnum.Alike[Type]:
  case Top
  case Bottom
  case Void
  case String
  case Char
  case Int
  case Long
  case Foreign(text: ScalaString)
  case Option(that: Type)
  case List(that: Type)
  case Tuple(types: Vector[Type])

  override def precedence: Int =
    this match
      case Option(_) | List(_) => 2
      case Tuple(_) => 1
      case _ => 10

  override def toString: ScalaString =
    this match
      case Top => "%Any"
      case Bottom => "⊥"
      case Void => "%Void"
      case String => "%String"
      case Char => "%Char"
      case Int => "%Int"
      case Long => "%Long"
      case Foreign(x) => s"$${$x}"
      case Option(x) => s"${bra(x)}?"
      case List(x) => s"${bra(x)}*"
      case Tuple(xs) => xs.map(bra).mkString(" × ")

  override def compareAlike(that: Type): Int =
    (this, that) match
      case (Foreign(a), Foreign(b)) => a `compare` b
      case (Option(a), Option(b)) => a `compare` b
      case (List(a), List(b)) => a `compare` b
      case (Tuple(a), Tuple(b)) => a `compareAll` b
      case _ => 0


object Type:
  def fromString(str: String): Type =
    str match
      case "%Any" => Type.Top
      case "%Void" => Type.Void
      case "%String" => Type.String
      case "%Char" => Type.Char
      case _ => Type.Foreign(str)

  //// Belongs to TypeSpec, but moved here to not be orphaned
  extension (thiz: ScalaOption[Type])
    def toStringOrWildcard: String = thiz.map(_.toString).getOrElse("_")
    def toStringWithSep: String = s" : $toStringOrWildcard"
