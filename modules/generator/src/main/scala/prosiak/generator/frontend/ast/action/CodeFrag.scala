package prosiak.generator.frontend.ast.action
import prosiak.generator.common.data.OrderedEnum


enum CodeFrag extends OrderedEnum.Alike[CodeFrag]:
  case RawText(text: String)
  case ArgHole(index: Int)
  case ArgStart(index: Int)
  case ArgEnd(index: Int)
  case Start
  case End

  override def toString: String =
    this match
      case RawText(x) => x
      case ArgHole(n) => s"%${n}"
      case ArgStart(n) => s"%start${n}"
      case ArgEnd(n) => s"%end${n}"
      case Start => "%start"
      case End => "%end"


  override def compareAlike(that: CodeFrag): Int = 
    (this, that) match
      case (RawText(a), RawText(b)) => a.compare(b)
      case (ArgHole(a), ArgHole(b)) => a.compare(b)
      case (ArgStart(a), ArgStart(b)) => a.compare(b)
      case (ArgEnd(a), ArgEnd(b)) => a.compare(b)
      case _ => sys.error("impossible")


object CodeFrag:
  def joinAdjacentRawTexts(frags: Vector[CodeFrag]): Vector[CodeFrag] =
    def loop(todos: List[CodeFrag], textAccum: String, fragAccum: List[CodeFrag]): List[CodeFrag] =
      def flush = if textAccum.isEmpty then fragAccum else RawText(textAccum) :: fragAccum
      todos match
        case Nil => flush
        case frag :: more => frag match
          case RawText(x) => loop(more, textAccum + x, fragAccum)
          case _ => loop(more, "", frag :: flush)
    loop(frags.toList, "", Nil).reverse.toVector

  val open = RawText("{")
  val close = RawText("}")
  val perc = RawText("%")

