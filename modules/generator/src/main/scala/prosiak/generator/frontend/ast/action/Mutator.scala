package prosiak.generator.frontend.ast.action
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.data.OrderedEnum
import prosiak.generator.common.data.character.FuzzyChar


enum Mutator extends OrderedEnum.Alike[Mutator]:
  case Ignore
  case Perform(code: Code)
  case RaiseError(code: Option[Code])
  case Expected(char: FuzzyChar) //// Does not occur in source

  override def toString: String =
    this match
      case Ignore         => s"%ignore"
      case Perform(c)     => s"%do ${c}"
      case RaiseError(mc) => s"%error${mc.mkStringOpt}"
      case Expected(ch)   => s"%expected${ch.toString}"

  override def compareAlike(that: Mutator): Int = 
    (this, that) match
      case (Perform(a), Perform(b)) => a `compare` b
      case (RaiseError(a), RaiseError(b)) => a `compare` b
      case (Expected(a), Expected(b)) => a `compare` b
      case _ => sys.error("impossible")

  def getCode: Option[Code] =
    this match
      case Perform(c)         => Some(c)
      case RaiseError(mc)     => mc
      case _                  => None

  def modCode(f: Code => Code): Mutator =
    this match
      case Perform(c)         => Perform(f(c))
      case RaiseError(mc)     => RaiseError(mc.map(f))
      case _                  => this


object Mutator:
  object RaiseError:
    def apply(text: String): RaiseError = RaiseError(Some(Code(text)))