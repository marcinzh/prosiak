package prosiak.generator.common.data
import scala.reflect.Enum


trait HasPrecedence[This <: HasPrecedence[This]]:
  def precedence: Int
  
  final def bra(that: This): String =
    val s = that.toString
    if that.precedence < this.precedence then
      s"($s)"
    else
      s
