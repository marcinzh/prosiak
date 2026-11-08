package prosiak.generator.backend.common
import scala.language.implicitConversions
import prosiak.generator.frontend.ast.defn.Wall
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.language.Language.{Toplevel, EncodedNumericTable}
import prosiak.generator.backend.common.language.printer.Printer
import prosiak.generator.backend.common.language.printers.{ScalaPrinter, JavaPrinter}
import prosiak.generator.backend.common.patch.{Patch, Layout}
import prosiak.generator.backend.common.numeric.{Word, Encoder}


abstract class AbstractTemplate(printer: Printer):
  implicit def intToPatch(n: Int): Patch = Patch.Simple(n.toString)
  implicit def strToPatch(s: String): Patch = Patch.Simple(s)
  implicit def typToPatch(t: Type): Patch = printer.doType(t)

  implicit def wallOfText(wot: Wall): Patch =
    Layout.pseudoInterpolate(Vector(wot.lines.mkString("", "\n", "\n")), true)
  
  implicit def toplevelToPatch(x: Toplevel): Patch = printer(x)

  implicit def numsToPatch[T: Word](nums: Vector[T]): Patch = printer.doEncodedNumericTable(Encoder.embed(nums))

  implicit def dictToPatch(td: TokenDictionary): Patch = printer.doEncodedTokenNameTable(td.embed)

  extension (thiz: StringContext)
    def template(args: Patch*): Patch = Layout.interpolate(thiz.parts, args, true)


object AbstractTemplate:
  abstract class Scala extends AbstractTemplate(ScalaPrinter)
  abstract class Java extends AbstractTemplate(JavaPrinter)
