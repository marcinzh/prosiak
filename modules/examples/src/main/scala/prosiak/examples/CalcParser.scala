package prosiak.examples
import prosiak.makro.Syntax._


object CalcParser extends Example[Double]("calc"):
  val samples = List(
    "10 - (4 + 1) / 2",
  )

  def parser() = _prosiak"""
    %%lexis
    token =
      | %eof -> %halt
      | %keyword
      | WHITE
      | #number

    WHITE = '\_ \t \n \r'

    #number : ${typ[Double]} = [int (exp? | frac exp?)] -> ${java.lang.Double.valueOf(_: String)}

    int = "0" | ['1..9' '0..9'*]
    frac = "." '0..9'+
    exp = %"e" '+ -'? '0..9'+

    %%syntax
    expr : ${typ[Double]} =
      | expr "+" term -> ${(_: Double) + (_: Double)}
      | expr "-" term -> ${(_: Double) - (_: Double)}
      | term

    term =
      | term "*" factor -> ${(_: Double) * (_: Double)}
      | term "/" factor -> ${(_: Double) / (_: Double)}
      | factor

    factor =
      | #number
      | "(" expr ")"
      | "-" factor -> ${-(_: Double)}
  """
