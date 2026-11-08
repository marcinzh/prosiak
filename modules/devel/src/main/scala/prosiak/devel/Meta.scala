package prosiak.devel
import prosiak.generator.common.FileExtensions._
import prosiak.generator.Generator


object Meta:
  def gen() =
    val pathIn = s"modules/devel/src/main/scala/prosiak/devel/grammar/meta.prosiak"
    val pathOut = s"modules/generator/src/main/scala/prosiak/generator/frontend/metaparser/Prosiak.scala"
    val source = pathIn.toFile.readString
    val result = Generator.run(source)
    result.printLog()
    result.dropLog.foreach(output => pathOut.toFile.writeString(header ++ output))

  private val header = 
  s"""|////********************************************************************************
      |////     This file was generated mechanically by 'sbt devel/run meta'
      |////********************************************************************************
      |""".stripMargin
