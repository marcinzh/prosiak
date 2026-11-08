package prosiak.generator.common
import java.lang.Thread
import java.io.File
import java.nio.file.{Files, Path}
import java.nio.charset.StandardCharsets.UTF_8
import scala.util.Using


object FileExtensions:
  extension (thiz: String)
    def toFile: File = new File(thiz)
    def toResource: Resource = new Resource(thiz)

  extension (thiz: File)
    def /(text: String) = new File(thiz, text)
    def readString: String = Files.readString(thiz.toPath(), UTF_8)
    def writeString(content: String): Unit = Files.writeString(thiz.toPath(), content, UTF_8)

  final class Resource(path: String):
    def /(text: String) = new Resource(s"$path/$text")
    def readString: String =
      val loader = Option(Thread.currentThread().getContextClassLoader)
        .getOrElse(getClass.getClassLoader)
      val stream = loader.getResourceAsStream(path)
      if stream == null then
        throw java.io.FileNotFoundException(s"Resource not found: $path")
      Using.resource(stream)(s => String(s.readAllBytes(), UTF_8))
