package prosiak.generator.middle.felix.vmachine
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.data.OrderedEnum
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.frontend.ast.action.Code


enum MutInstruction extends OrderedEnum.Alike[MutInstruction] with AnyInstruction:
  case Nop
  case Cut
  case EmitKeyword(text: String)
  case EmitHashtag(name: String, srcs: Vector[Register.General], code: Option[Code])
  case RaiseError(srcs: Vector[Register.General], code: Option[Code])
  case Expected(char: FuzzyChar)
  case CallProcedure(srcs: Vector[Register.General], code: Code)


  override def compareAlike(that: MutInstruction): Int =
    (this, that) match
      case (EmitKeyword(a), EmitKeyword(b)) => a `compare` b
      case (EmitHashtag(a, xs, c), EmitHashtag(b, ys, d)) => (a `compare` b) `orElseCompare` { (xs `compareAll` ys) `orElseCompare` { c `compare` d } } 
      case (RaiseError(as, c), RaiseError(bs, d)) => (as `compareAll` bs) `orElseCompare` { c `compare` d }
      case (Expected(a), Expected(b)) => a `compare` b
      case (CallProcedure(as, c), CallProcedure(bs, d)) => (as `compareAll` bs) `orElseCompare` { c `compare` d }
      case _ => sys.error("impossible")


  override def toString: String =
    this match
      case Nop => "Nop"
      case Cut => "Cut"
      case EmitKeyword(text) => s"Emit ${text.quote}"
      case EmitHashtag(text, srcs, code) =>
        val xs = if srcs.isEmpty then "" else srcs.map(_.name).mkString("(", ", ", ")")
        s"Emit #$text$xs${code.getOrElse("")}"
      case RaiseError(srcs, code) =>
        val xs = if srcs.isEmpty then "" else srcs.map(_.name).mkString("(", ", ", "), ")
        s"Error$xs${code.getOrElse("")}"
      case Expected(char) => s"Expected $char"
      case CallProcedure(srcs, code) => s"Call(${srcs.map(_.name).mkString(", ")})$code"
