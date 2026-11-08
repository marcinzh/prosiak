package prosiak.generator.middle.felix.rx
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.{OrderedEnum, HasPrecedence}
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.frontend.ast.expr.Times
import prosiak.generator.frontend.typ.Type
import RxMatchers._


enum Rx extends OrderedEnum.Alike[Rx] with HasPrecedence[Rx]:
  case Epsilon
  case Never
  case Always
  case Const(ch: FuzzyChar)
  case Not(arg: Rx)
  case Arrow(arg: Rx, action: Action)
  case Rep(lhs: Rx, rhs: Rx, times: Times)
  case Jux(lhs: Rx, rhs: Rx)
  case And(lhs: Rx, rhs: Rx)
  case Or(lhs: Rx, rhs: Rx)

  override def compareAlike(that: Rx): Int =
    (this, that) match
      case (Nullary(), Nullary()) => 0
      case (Const(a), Const(b)) => a `compare` b
      case (Arrow(a, x), Arrow(b, y)) => (a `compare` b) `orElseCompare` { x `compare` y }
      case (Binary(a, x), Binary(b, y)) => (a `compare` b) `orElseCompare` { x `compare` y }
      case (Rep(a, x, t), Rep(b, y, u)) => (a `compare` b) `orElseCompare` { (x `compare` y) `orElseCompare` { t `compare` u } }
      case (Not(a), Not(b)) => a `compare` b
      case _ => sys.error("impossible")

  override def precedence: Int =
    this match
      case Epsilon | Never | Always | Const(_) => 10
      case Not(_) => 9
      case Rep(_, _, _) => 8
      case Arrow(_, _) => 7
      case Jux(_, _) => 3
      case And(_, _) => 2
      case Or(_, _) => 1

  override def toString: String =
    this match
      case Epsilon => "ε"
      case Never => "∅"
      case Always => "∞"
      case Const(ch) => ch.toString
      case Not(a) => s"~${bra(a)}"
      case Arrow(a, x) => s"${bra(a)} -> $x"
      case Rep(a, Epsilon, x) => s"${bra(a)}$x"
      case Rep(a, b, x) => s"($a / $b)$x"
      case Jux(a, b) => s"${bra(a)} ${bra(b)}"
      case And(a, b) => s"${bra(a)} & ${bra(b)}"
      case Or(a, b) => s"${bra(a)} | ${bra(b)}"


  def toMultilineString(indent: String = "\t"): String =
    this match
      case Or(_, _) => flattenOrs.mkString(s"\n$indent| ", s"\n$indent| ", "")
      case _ => toString

  private def flattenOrs: Vector[Rx] = 
    this match
      case Or(a, b) => a.flattenOrs ++ b.flattenOrs
      case a => Vector(a)


private object RxMatchers:
  import Rx._

  object Nullary:
    def unapply(rx: Rx) = rx match
      case Epsilon | Never | Always => true
      case _ => false

  object Binary:
    def unapply(rx: Rx) = rx match
      case Or(a, b) => Some((a, b))
      case And(a, b) => Some((a, b))
      case Jux(a, b) => Some((a, b))
      case _ => None
