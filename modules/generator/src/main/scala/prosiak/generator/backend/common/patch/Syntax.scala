package prosiak.generator.backend.common.patch
import scala.language.implicitConversions


object Syntax:
  extension (thiz: StringContext)
    def inlin(args: Patch*): Patch = Layout.interpolate(thiz.parts, args, isBlock = false)
    def block(args: Patch*): Patch = Layout.interpolate(thiz.parts, args, isBlock = true)

  //@#@TODO Couldn't make `given`s work
  implicit def convertStringToPatch(x: String): Patch = Patch.Simple(x)
  implicit def convertIntToPatch(x: Int): Patch = Patch.Simple(x.toString)

  // given Conversion[Int, Patch] = (x: Int) => Patch.Simple(x.toString)
  // given Conversion[String, Patch] = (x: String) => Patch.Simple(x)
