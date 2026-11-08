package prosiak.generator.middle.larry.vmachine
import prosiak.generator.common.TextExtensions._
import prosiak.generator.frontend.ast.action.Code
import prosiak.generator.frontend.typ.Type


enum Instruction:
  case Invoke(sel: Selector, code: Code)
  case Error(sel: Selector, mayCode: Option[Code])
  case ReduceTuple(sel: Selector)
  case SelectOne(sel: Selector)
  case PushVoid
  case PushNone
  case ReduceSome
  case PushEmptyList
  case ReduceSingletonList
  case AppendToList
  case AppendToListWithSep

  override def toString: String =
    this match
      case SelectOne(sel) =>
        sel match
          case Selector(1, Vector(0), _) => "Pass"
          case _ => s"SelectOne($sel)"
      case ReduceTuple(sel) =>
        sel match
          case Selector(1, Vector(0), _) => "Pass"
          case _ => s"ReduceTuple($sel)"
      case Invoke(sel, c) => s"Invoke($sel, $c)"
      case Error(sel, mc) => s"Error($sel${mc.mkStringOpt(", ")}"
      case _ => super.toString


object Instruction:
  val Pass = Instruction.selectFirstOf(1)

  def selectFirstOf(n: Int): Instruction =
    SelectOne(Selector(n, Vector(0), Vector.fill(n)(Type.Top)))
