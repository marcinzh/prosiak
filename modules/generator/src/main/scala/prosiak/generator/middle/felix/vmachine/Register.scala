package prosiak.generator.middle.felix.vmachine
import prosiak.generator.frontend.typ.Type


enum Register extends Ordered[Register]:
  def localIndex: Int
  def globalIndex: Int

  case General(override val globalIndex: Int, override val localIndex: Int, typ: Type)
  case SliceMarker(override val globalIndex: Int, override val localIndex: Int)
  case LookaheadMarker(override val globalIndex: Int, override val localIndex: Int)
  case ListAccumulator(override val globalIndex: Int, override val localIndex: Int, elementType: Type)
  case OptionAccumulator(override val globalIndex: Int, override val localIndex: Int, elementType: Type)

  def name: String =
    val letter = this match
      case _: General => 'R'
      case _: SliceMarker => 'S'
      case _: LookaheadMarker => 'B'
      case _: ListAccumulator => 'L'
      case _: OptionAccumulator => 'O'
    "%c%02d".format(letter, localIndex)

  def proName: String = s"pro${name}"
  def proNameWithSuffix(suffix: String): String = s"$proName$suffix"

  def kind: Register.Kind =
    this match
      case _: General => Register.Kind.General
      case _: SliceMarker => Register.Kind.SliceMarker
      case _: LookaheadMarker => Register.Kind.LookaheadMarker
      case _: ListAccumulator => Register.Kind.ListAccumulator
      case _: OptionAccumulator => Register.Kind.OptionAccumulator

  override def compare(that: Register): Int = this.globalIndex.compare(that.globalIndex)


object Register:
  enum Kind:
    case General
    case SliceMarker
    case LookaheadMarker
    case ListAccumulator
    case OptionAccumulator
