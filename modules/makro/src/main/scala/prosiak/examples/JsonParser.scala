package prosiak.examples
import java.lang.{Double => JDouble, Integer => JInteger}
import prosiak.makro.Syntax._


object JsonParser extends Example[Any]("json"):
  val samples = List(
    """{"abc" : [1,-2, 3], "fp":13.37, "o":{"x": 1, "": ""},"OMG":"OK"}"""
  )

  def parser() =
    val strbuf = new StringBuilder
    def strDone() = { val s = strbuf.toString(); strbuf.clear(); s }

    _prosiak"""
      %%lexis
      %start token =
        | %eof -> %halt
        | %keyword
        | WHITE
        | #number
        | '"' -> %goto string

      WHITE = '\_ \t \n \r'

      #number : ${typ[Double]} = [int (exp? | frac exp?)] -> ${JDouble.valueOf(_: String)}

      int = "-"? ["0" | '1..9' '0..9'*]
      frac = "." '0..9'+
      exp = %"e" '+ -'? '0..9'+
      hex = '0..9 a..f A..F'


      %start #string : ${typ[String]} =
        | '"'        -> %emit ${strDone()}, %goto token
        | ()         -> %emit ${strDone()}, %goto token, %error ${"Unterminated string"}
        | <'\\'> esc -> %do ${strbuf += (_: Char)}
        | _          -> %do ${strbuf += (_: Char)}

      esc : %Char =
        | '\\ \" /'
        | 'bfnrt'       -> ${(x: Char) => "\b\f_\n\r\t".apply((x.toInt - 96) >>> 2)}
        | <'u'> [hex^4] -> ${JInteger.parseInt(_: String, 16).toChar}
        | _             -> %0

      %%syntax
      value : %Any =
        | #string
        | #number
        | "true"  -> ${true}
        | "false" -> ${false}
        | "null"  -> ${null}
        | "[" (value / ",")* "]"
        | "{" (kv / ",")* "}" -> ${Map.empty[String, Any] ++ (_: Vector[(String, Any)])}

      kv = #string ":" value
    """
