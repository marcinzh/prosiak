package prosiak.generator.frontend.ast.action
import prosiak.generator.common.data.OrderedEnum


enum Jump extends OrderedEnum.Alike[Jump]:
  case GoTo(target: String)
  case GoSub(target: String)
  case Return
  case Halt

  override def toString: String =
    this match
      case GoTo(target: String)  => s"%goto $target"
      case GoSub(target: String) => s"%gosub $target"
      case Return                => "%return"
      case Halt                  => "%halt"

  override def compareAlike(that: Jump): Int = 
    (this, that) match
      case (GoTo(a), GoTo(b)) => a `compare` b
      case (GoSub(a), GoSub(b)) => a `compare` b
      case _ => sys.error("impossible")
