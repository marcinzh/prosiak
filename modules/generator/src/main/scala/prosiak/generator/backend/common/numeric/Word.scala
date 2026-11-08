package prosiak.generator.backend.common.numeric


final class Word[W](
  val bytesPerWord: Int,
  toInt: W => Int,
  val name: String,
):
  private val mask = -1 >>> (32 - bytesPerWord * 8)
  private val formatter = s"%0${bytesPerWord * 2}x"
  def doFormat(w: W): String = formatter.format(toInt(w) & mask)



object Word:
  given Word[Byte] = Word(1, +_, "Byte")
  given Word[Short] = Word(2, +_, "Short")
  given Word[Int] = Word(4, +_, "Int")

  object Syntax:
    extension [W](thiz: W)
      def toHex(using ev: Word[W]): String = ev.doFormat(thiz)
