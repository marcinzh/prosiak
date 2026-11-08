package prosiak.generator.frontend.metaparser
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.SrcLoc
import prosiak.generator.common.FileExtensions._
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.Root


object MetaParser:
  def fromString(source: String): Root !! LogFx = run(source)

  def fromPath(path: String): Root !! LogFx = run(path.toFile.readString)

  def run(source: String): Root !! LogFx =
    `do`:
      val locator = SrcLoc.Locator(source)
      val parser = Prosiak()
      parser.parser.locator = locator
      parser.parse(source) match
        case Right(root) => root
        case Left(es) => LogFx.manyErrors(es.map(e => Error.SyntaxError(e.message, locator.make(e.start, e.end)))).!
