package prosiak.runtime
import java.lang.Integer.parseInt
import java.util.Base64
import java.util.zip.InflaterInputStream
import java.io.ByteArrayInputStream


object Util:
  def decodeTokenNames(encoded: String): Array[String] = encoded.split('\n')

  /** Reverse of `prosiak.generator.backend.common.numeric.Encoder.encodeBytes` */
  def decodeBytes(encoded: String): Array[Byte] =
    val compressed = Base64.getUrlDecoder.decode(encoded)
    val in = new InflaterInputStream(new ByteArrayInputStream(compressed))
    try in.readAllBytes()
    finally in.close()

  /** Reverse of `prosiak.generator.backend.common.numeric.Encoder.encodeShorts` */
  def decodeShorts(encoded: String): Array[Short] =
    val bytes = decodeBytes(encoded)
    val shorts = new Array[Short](bytes.size / 2)
    var i = 0
    while i < shorts.size do
      val hi = bytes(i * 2) & 0xFF
      val lo = bytes(i * 2 + 1) & 0xFF
      shorts(i) = ((hi << 8) | lo).toShort
      i += 1
    shorts

  def escapeChar(ch: Char): String =
    ch match
      case '\\' => "\\\\"
      case '\b' => "\\b"
      case '\f' => "\\f"
      case '\n' => "\\n"
      case '\r' => "\\r"
      case '\t' => "\\t"
      case '\'' => "\\'"
      case ' '  => "\\_"
      case _ =>
        if (ch <= '\u001f') || (ch == '\u007f') then
          "\\x%02x".format(ch.toInt)
        else
          ch.toString
