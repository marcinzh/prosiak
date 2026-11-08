package prosiak.generator.common.data.character
import java.lang.{Character => JC}
import prosiak.generator.common.TextExtensions._


final case class CodePoint(value: Int):
  override def toString: String = new String(Array(value), 0, 1)

  def toInt: Int = value
  def escape: String = toString.escape
  def escapeCSI: String = toString.escape(EscapeConfig.sqHexSpace)

  def unfoldCaseInsensitively: Vector[CodePoint] =
    val lower = JC.toLowerCase(value)
    val upper = JC.toUpperCase(value)
    (lower == value, upper == value) match
      case (true, true) => Vector(this)
      case (true, false) => Vector(this, CodePoint(upper))
      case (false, true) => Vector(CodePoint(lower), this)
      case (false, false) => Vector(CodePoint(lower), this, CodePoint(upper))


object CodePoint:
  def apply(value: Char): CodePoint = CodePoint(value.toInt)

  object Syntax:
    extension (thiz: Char)
      def toCodePoint: CodePoint = CodePoint(thiz)

    extension (thiz: String)
      def toCodePoints: Vector[CodePoint] = thiz.codePoints.toArray.iterator.map(CodePoint(_)).toVector
