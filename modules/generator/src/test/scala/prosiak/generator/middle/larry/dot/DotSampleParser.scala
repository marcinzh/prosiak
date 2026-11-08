package prosiak.generator.middle.larry.dot
import scala.util.chaining._
import prosiak.generator.common.TextExtensions._


object DotSampleParser:
  def apply(text: String): DotSample =
    val Vector(grammarLines, firstSetLines, followSetLines) =
      text.properSplit("\n\n")
      .map(_.properSplit("\n"))
      .map(_.map(_.trim).filter(_.nonEmpty))

    DotSample(
      grammar = parseGrammar(grammarLines),
      nullable = parseNullable(firstSetLines),
      firstSet = parseFirstSet(firstSetLines),
      followSet = parseFollowSet(followSetLines),
    )

  private val arrowRx = raw"(\w+)\s*->\s*(.+)".r
  private def parseArrow(text: String): (String, String) =
    val arrowRx(a, b) = text: @unchecked
    (a, b)

  private def parseLinesMapRhs[A](lines: Vector[String])(f: String => A): Vector[(String, A)] =
    lines.map(parseArrow)
    .map { case (a, b) => (a, f(b)) }

  private def parseNullable(lines: Vector[String]): Set[String] =
    parseLinesMapRhs(lines)(_.contains("ε"))
    .collect { case (x, true) => x }
    .toSet

  private def parseFirstSet(lines: Vector[String]): Map[String, Set[String]] =
    parseLinesMapRhs(lines)(parseFirstSetRhs).toMap

  private def parseFollowSet(lines: Vector[String]): Map[String, Set[String]] =
    parseLinesMapRhs(lines)(parseFollowSetRhs).toMap

  private def parseFirstSetRhs(text: String): Set[String] =
    text.trim.properSplit(' ').filter(_ != "ε").toSet

  private def parseFollowSetRhs(text: String): Set[String] =
    text.trim.properSplit(' ').toSet

  private def parseOr(text: String): String =
    text.trim.properSplit(" | ").map:
      case "ε" => "()"
      case x => x.properSplit(' ').map(parseSymb).mkString(" ")
    .mkString(" | ")

  private val nontRx = raw"[A-Z][A-Z0-9_]*".r
  private def parseSymb(text: String): String =
    require(text != "ε")
    require(text.nonEmpty)
    require(text.trim == text)
    if nontRx.matches(text) then text else s"\"$text\""

  private def parseGrammar(lines: Vector[String]): String =
    parseLinesMapRhs(lines)(parseOr)
    .map { case (a, b) => s"$a = $b" }
    .mkString("\n")
