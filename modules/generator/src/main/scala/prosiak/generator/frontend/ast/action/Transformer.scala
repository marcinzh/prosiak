package prosiak.generator.frontend.ast.action
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.OrderedEnum


enum Transformer extends OrderedEnum.Alike[Transformer]:
  case Tuplify(args: Vector[Int])
  case Invoke(code: Code)
  
  override def compareAlike(that: Transformer): Int = 
    (this, that) match
      case (Tuplify(a), Tuplify(b)) => a `compareAll` b
      case (Invoke(a), Invoke(b)) => a `compare` b
      case _ => sys.error("impossible")

  override def toString: String =
    this match
      case Transformer.Discard => "%discard"
      case Transformer.Select(i) => s"%$i"
      case Transformer.Tuplify(is) => is.map("%" + _).mkString("(", ", ", ")")
      case Transformer.Invoke(c) => c.toString

  def getCode: Option[Code] =
    this match
      case Invoke(c) => Some(c)
      case _ => None

  def modCode(f: Code => Code): Transformer =
    this match
      case Invoke(c) => Invoke(f(c))
      case _ => this


object Transformer:
  val Discard = Tuplify(Vector())

  object Select:
    def apply(n: Int): Transformer = Tuplify(Vector(n))
    def unapply(x: Tuplify) = if x.args.size == 1 then x.args.headOption else None
