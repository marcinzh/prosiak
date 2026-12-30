package prosiak.examples


abstract class Example[T](val name: String):
  def parser(): prosiak.runtime.Combine[T]
  val samples: List[String]


object Main:
  def main(args: Array[String]): Unit =
    args.headOption match
      case None =>
        println(s"Available examples:")
        registry.foreach(x => println(x.name))
      case Some(name) =>
        val example = registry.find(_.name == name).get
        for sample <- example.samples do
          println(s"Input: ${sample}")
          example.parser().parse(sample) match
            case Right(x) => println(s"Output: ${x}")
            case Left(xs) => xs.foreach(println)


  val registry = List(CalcParser, JsonParser)
