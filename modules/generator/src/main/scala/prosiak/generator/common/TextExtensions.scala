package prosiak.generator.common
import scala.util.matching.Regex


object TextExtensions:
  extension (thiz: String)
    def properSplit(sep: Char): Vector[String] =
      def loop(start: Int, acc: Vector[String]): Vector[String] =
        thiz.indexOf(sep, start) match
          case -1 => acc :+ thiz.slice(start, thiz.size)
          case end => loop(end + 1, acc :+ thiz.slice(start, end))
      loop(0, Vector())

    def properSplit(sep: String): Vector[String] =
      def loop(start: Int, acc: Vector[String]): Vector[String] =
        thiz.indexOf(sep, start) match
          case -1 => acc :+ thiz.slice(start, thiz.size)
          case end => loop(end + sep.size, acc :+ thiz.slice(start, end))
      loop(0, Vector())

    def properSplit(sep: Regex): Vector[String] =
      val iter = sep.findAllMatchIn(thiz)
      def loop(start: Int, acc: Vector[String]): Vector[String] =
        if iter.hasNext then
          val m = iter.next()
          loop(m.end, acc :+ thiz.slice(start, m.start))
        else
          acc :+ thiz.slice(start, thiz.size)
      loop(0, Vector())

    def properSplitNonEmpty(sep: Char): Vector[String] = if thiz.isEmpty then Vector() else properSplit(sep)
    def properSplitNonEmpty(sep: String): Vector[String] = if thiz.isEmpty then Vector() else properSplit(sep)
    def properSplitNonEmpty(sep: Regex): Vector[String] = if thiz.isEmpty then Vector() else properSplit(sep)


    def escape(config: EscapeConfig): String = thiz.flatMap(_.escape(config))
    def quote(config: EscapeConfig): String = s"\"${thiz.escape(config)}\""
    def escape: String = escape(EscapeConfig.dqHex)
    def quote: String = quote(EscapeConfig.dqHex)


  extension (thiz: Char)
    def escape(config: EscapeConfig): String = 
      thiz match
        case '\\' => "\\\\"
        case '\b' => "\\b"
        case '\f' => "\\f"
        case '\n' => "\\n"
        case '\r' => "\\r"
        case '\t' => "\\t"
        case '\'' if config.singleQuote => "\\'"
        case '\"' if config.doubleQuote => "\\\""
        case ' '  if config.space => "\\_"
        case x if (x <= '\u001f') || (x == '\u007f') =>
          (if config.twoDigitHex then "\\x%02x" else "\\u%04x").format(x.toInt)
        case _ => thiz.toString


  extension [T](thiz: Option[T])
    def mkStringOpt(sep: String): String = thiz.map(x => s"$sep$x").getOrElse("")
    def mkStringOpt: String = mkStringOpt(" ")


  final case class EscapeConfig(
    singleQuote: Boolean = false, 
    doubleQuote: Boolean = false, 
    twoDigitHex: Boolean = false,
    space: Boolean = false,
  )

  object EscapeConfig:
    val dqHex = EscapeConfig(doubleQuote = true, twoDigitHex = true)
    val sqHexSpace = EscapeConfig(singleQuote = true, twoDigitHex = true, space = true)
