package prosiak.generator.backend.common.numeric
import java.util.Base64
import java.util.zip.DeflaterOutputStream
import java.io.ByteArrayOutputStream
import prosiak.generator.backend.common.language.Language.EncodedNumericTable
import prosiak.generator.backend.common.numeric.Word.Syntax._


object Encoder:
  /** Reverse of `prosiak.runtime.Util.decodeBytes` */
  def encodeBytes(bytes: Array[Byte]): String =
    val baos = new ByteArrayOutputStream()
    val out = new DeflaterOutputStream(baos)
    try out.write(bytes)
    finally out.close()
    Base64.getUrlEncoder.withoutPadding().encodeToString(baos.toByteArray)

  /** Reverse of `prosiak.runtime.Util.decodeShorts` */
  def encodeShorts(shorts: Array[Short]): String =
    val bytes = new Array[Byte](shorts.size * 2)
    var i = 0
    while i < shorts.size do
      val x = shorts(i).toInt
      bytes(i * 2) = ((x >>> 8) & 0xFF).toByte
      bytes(i * 2 + 1) = (x & 0xFF).toByte
      i += 1
    encodeBytes(bytes)


  def embed[T: Word](numbers: Vector[T]) =
    val w = summon[Word[T]]
    val encoded = w.bytesPerWord match
      case 1 => encodeBytes(numbers.asInstanceOf[Vector[Byte]].toArray)
      case 2 => encodeShorts(numbers.asInstanceOf[Vector[Short]].toArray)
    EncodedNumericTable(w.name, encoded)
