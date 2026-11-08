package prosiak.generator.middle.felix.vmachine
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.OrderedEnum
import prosiak.generator.frontend.ast.action.Code


enum DataInstruction extends OrderedEnum.Alike[DataInstruction] with AnyInstruction:
  case Void(dest: Register.General)
  case Clear(dest: Register.General)
  case Move(dest: Register.General, src: Register.General)
  case TupleCtor(dest: Register.General, srcs: Vector[Register.General])

  case MarkLookahead(dest: Register.LookaheadMarker)
  case SliceStart(dest: Register.SliceMarker)
  case SliceEnd(dest: Register.SliceMarker)
  case CaptureSlice(dest: Register.General, src: Register.SliceMarker)
  case CaptureChar(dest: Register.General)

  case EmptyListCtor(dest: Register.ListAccumulator)
  case AppendToList(dest: Register.ListAccumulator, src: Register.General)
  case ListDtor(dest: Register.General, src: Register.ListAccumulator)

  case NoneCtor(dest: Register.OptionAccumulator)
  case SomeCtor(dest: Register.OptionAccumulator, src: Register.General)
  case OptionDtor(dest: Register.General, src: Register.OptionAccumulator)

  case CallFunction(dest: Register.General, srcs: Vector[Register.General], code: Code)



  override def toString: String =
    this match
      case Void(dest) => s"${dest.name}=Void"
      case Clear(dest) => s"Clear(${dest.name})"
      case Move(dest, src) => s"${dest.name}=${src.name}"
      case TupleCtor(dest, srcs) => s"${dest.name}=Tuple(${srcs.map(_.name).mkString(", ")})"
      case MarkLookahead(dest) => s"${dest.name}=MarkLookahead"
      case SliceStart(dest) => s"${dest.name}=SliceStart"
      case SliceEnd(dest) => s"${dest.name}=SliceEnd"
      case CaptureSlice(dest, src) => s"${dest.name}=CaptureSlice(${src.name})"
      case CaptureChar(dest) => s"${dest.name}=CaptureChar"
      case EmptyListCtor(dest) => s"${dest.name}=[]"
      case AppendToList(dest, src) => s"${dest.name}+=${src.name}"
      case ListDtor(dest, src) => s"${dest.name}=ListDtor(${src.name})"
      case NoneCtor(dest) => s"${dest.name}=None"
      case SomeCtor(dest, src) => s"${dest.name}=Some(${src.name})"
      case OptionDtor(dest, src) => s"${dest.name})=OptionDtor(%{${src.name}})"
      case CallFunction(dest, srcs, code) => s"${dest.name}=Call(${srcs.map(_.name).mkString(", ")})$code"


  override def compareAlike(that: DataInstruction): Int =
    (this, that) match
      case (Void(a), Void(b)) => a `compare` b
      case (Clear(a), Clear(b)) => a `compare` b
      case (Move(a, x), Move(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (TupleCtor(a, xs), TupleCtor(b, ys)) => (a `compare` b) orElseCompare { xs `compareAll` ys }
      case (MarkLookahead(a), MarkLookahead(b)) => a `compare` b
      case (SliceStart(a), SliceStart(b)) => a `compare` b
      case (SliceEnd(a), SliceEnd(b)) => a `compare` b
      case (CaptureSlice(a, x), CaptureSlice(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (CaptureChar(a), CaptureChar(b)) => a `compare` b
      case (EmptyListCtor(a), EmptyListCtor(b)) => a `compare` b
      case (AppendToList(a, x), AppendToList(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (ListDtor(a, x), ListDtor(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (NoneCtor(a), NoneCtor(b)) => a `compare` b
      case (SomeCtor(a, x), SomeCtor(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (OptionDtor(a, x), OptionDtor(b, y)) => (a `compare` b) orElseCompare { x `compare` y }
      case (CallFunction(a, x, s), CallFunction(b, y, t)) => (a `compare` b) orElseCompare { (x `compareAll` y) orElseCompare { s `compare` t } }
      case _ => sys.error("impossible")
