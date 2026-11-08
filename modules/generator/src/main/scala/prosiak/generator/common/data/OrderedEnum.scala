package prosiak.generator.common.data
import prosiak.generator.common.MiscExtensions._
import scala.reflect.Enum


object OrderedEnum:
  trait Simple[This <: Simple[This] & Enum] extends Ordered[This]:
    this: Enum =>
    final override def compare(that: This): Int =
      ordinal compare that.ordinal


  trait Alike[This <: Alike[This] & Enum] extends Ordered[This]:
    this: Enum =>
    def compareAlike(that: This): Int
  
    final override def compare(that: This): Int =
      if eq(that) then
        0
      else
        (ordinal `compare` that.ordinal).orElseCompare(compareAlike(that))
