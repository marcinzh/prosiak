package prosiak.generator
import prosiak.generator.common.TextExtensions._


/** Result of the parser generation.
  *
  * @param generated The generated parser, in the target language's source. `None` if any errors occured.
  * @param log List of errors and warnings.
  */
final case class Result(generated: Option[String], log: Vector[LogEntry]):
  /** Get the generated parser. */
  def dropLog: Option[String] = generated

  /** Count of errors in [[log]]. */
  def errorCount = log.count(_.isError)

  /** Prints the [[log]] to `stderr`. */
  def printLog(summary: Boolean = true): Unit =
    for entry <- log do
      val sl = entry.srcLocOpt.fold("")(x => s"${x.row}:${x.column} ")
      val text = s"$sl${entry.message}"
      if entry.isError then
        Result.line("error", 2, text)
      else
        Result.line("warning", 1, text)
    errorCount match
      case 0 =>
        val n = generated.map(_.properSplit('\n').size).getOrElse(0)
        Result.line("success", 0, s"$n lines of code generated.")
      case n =>
        Result.line("failure", 2, s"$n error${if n > 1 then "s" else ""} found.")


private object Result:
  val decorate: (String, Int) => String =
    if System.console() == null then
      (text: String, kind: Int) => text
    else
      (text: String, kind: Int) =>
        val color = kind match
          case 0 => Console.GREEN
          case 1 => Console.YELLOW
          case 2 => Console.RED
        s"${color}$text${Console.RESET}"

  def line(label: String, color: Int, text: String): Unit =
    Console.err.println(s"[prosiak:${decorate(label, color)}] $text")
