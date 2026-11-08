package prosiak.devel
import java.io.File
import scala.util.chaining._
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.FileExtensions._
import prosiak.generator.Generator


object Bootstrap:
  def copy() =
    copyDir(runtimeDir.toFile, bootstrapDir.toFile, _.toString.endsWith(".scala"))


  def gen() =
    val pathIn = s"modules/devel/src/main/scala/prosiak/devel/grammar/meta.prosiak"
    val pathOut = s"modules/generator/src/main/scala/prosiak/generator/frontend/metaparser/Prosiak.scala"
    val source = pathIn.toFile.readString
    val result = Generator.run(source)
    result.printLog()
    result.dropLog match
      case Some(output) => pathOut.toFile.writeString(substitute(output))
      case None => ()


  private val runtimeDir = "modules/runtime/src/main/scala/prosiak/runtime"
  private val bootstrapDir = "modules/bootstrap/src/main/scala/prosiak/bootstrap"

  private val header = 
  s"""|////********************************************************************************
      |////     This file was generated mechanically by 'sbt devel/run bootstrap copy'
      |////********************************************************************************
      |""".stripMargin


  private def copyDir(sourceDir: File, destDir: File, filter: File => Boolean) =
    def loop(sourceDir: File, destDir: File): Unit =
      def mirror(f: File) = destDir / f.getName

      val (dirs, files1) = sourceDir.listFiles.sortBy(_.toString).partition(_.isDirectory)
      val files = files1.filter(filter)

      if files.nonEmpty then
        destDir.mkdirs()
      for f <- files do
        copyFile(f, mirror(f))
      for d <- dirs do
        loop(d, mirror(d))
    loop(sourceDir, destDir)


  private def copyFile(sourceFile: File, destFile: File): Unit =
    println(s"copying: $sourceFile -> $destFile")
    sourceFile.readString
    .pipe(substitute(_))
    .pipe(header ++ _)
    .tap(destFile.writeString(_))


  private def substitute(text: String): String =
    text.replace("prosiak.runtime", "prosiak.bootstrap")
