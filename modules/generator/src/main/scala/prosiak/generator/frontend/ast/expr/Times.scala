package prosiak.generator.frontend.ast.expr
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.OrderedEnum


enum Times extends OrderedEnum.Alike[Times]:
  case AtLeast(override val min: Int)
  case Exactly(override val min: Int)
  case Between(override val min: Int, max: Int)

  val min: Int

  require(min >= 0)
  require(this match
    case Between(a, b) => a < b
    case _ => true
  )

  override def compareAlike(that: Times): Int = 
    (this, that) match
      case (AtLeast(a), AtLeast(b)) => a `compare` b
      case (Exactly(a), Exactly(b)) => a `compare` b
      case (Between(a, x), Between(b, y)) => (a `compare` b) `orElseCompare` (x `compare` y)
      case _ => sys.error("impossible")

  override def toString: String =
    this match
      case AtLeast(0)    => "*"
      case AtLeast(1)    => "+"
      case AtLeast(a)    => s"^${a}.."
      case Exactly(a)    => s"^${a}"
      case Between(0, b) => s"..${b}"
      case Between(a, b) => s"^${a}..${b}"

  def hasZero = min == 0

  def isFinite =
    this match
      case AtLeast(_) => false
      case _ => true

  def decrease =
    def f(x: Int) = (x - 1) max 0
    this match
      case AtLeast(a) => AtLeast(f(a))
      case Exactly(a) => Exactly(f(a))
      case Between(0, 1) => Exactly(0)
      case Between(a, b) => Between(f(a), f(b))


object Times:
  def apply(min: Int, max: Int): Times =
    if (min == max)
      Times.Exactly(min)
    else
      Times.Between(min, max)
