package prosiak.generator.frontend.ast.action
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.data.OrderedEnum


enum Emitter extends OrderedEnum.Alike[Emitter]:
  case Keyword(text: String)
  case Hashtag(name: String, code: Option[Code])
  case Nameless(code: Option[Code])

  override def toString: String =
    this match
      case Keyword(s)     => s"%keyword ${s.quote}"
      case Hashtag(s, mc) => s"%emit #${s}${mc.mkStringOpt}"
      case Nameless(mc)   => s"%emit _${mc.mkStringOpt}"

  override def compareAlike(that: Emitter): Int = 
    (this, that) match
      case (Keyword(a), Keyword(b)) => a `compare` b
      case (Hashtag(a, x), Hashtag(b, y)) => (a `compare` b) `orElseCompare` (x `compare` y)
      case (Nameless(a), Nameless(b)) => a `compare` b
      case _ => sys.error("impossible")

  def getCode: Option[Code] =
    this match
      case Hashtag(_, mc) => mc
      case Nameless(mc)   => mc
      case _              => None

  def modCode(f: Code => Code): Emitter =
    this match
      case Hashtag(x, mc) => Hashtag(x, mc.map(f))
      case Nameless(mc)   => Nameless(mc.map(f))
      case _              => this

