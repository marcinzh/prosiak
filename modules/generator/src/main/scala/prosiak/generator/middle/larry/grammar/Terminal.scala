package prosiak.generator.middle.larry.grammar
import prosiak.generator.common.TextExtensions._


enum Terminal:
  case Eof
  case Keyword(text: String)
  case Hashtag(name: String)

  override def toString =
    this match
      case Eof => "%eof"
      case Keyword(s) => s.quote
      case Hashtag(s) => s"#$s"


object Terminal:
  def makeAll(keywords: Vector[String], hashtags: Vector[String]): Vector[Terminal] =
    Vector(Terminal.Eof)
    ++ keywords.map(Terminal.Keyword(_))
    ++ hashtags.map(Terminal.Hashtag(_))
  