package prosiak.devel


object Main:
  def main(args0: Array[String]) =
    val args = args0.toList.map(_.toString)
    args.headOption.getOrElse("???") match
      case "meta" => Meta.gen()
      case "bootstrap" => args.tail match
        case "copy" :: Nil => Bootstrap.copy()
        case "gen" :: Nil => Bootstrap.gen()
        case _ => ???
      case _ => ???
