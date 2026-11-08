package prosiak.generator.common.infra
import turbolift.{!!, Signature, Effect, Handler}
import turbolift.effects.{ReaderEffect, WriterEffectK}
import turbolift.Extensions._
import turbolift.bindless._
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.FileExtensions._


trait DumpSignature extends Signature:
  def line(s: String): Unit !! ThisEffect
  def line: Unit !! ThisEffect = line("")
  def indent[A, U <: ThisEffect](body: A !! U): A !! U
  def section[A, U <: ThisEffect](label: String)(body: A !! U): A !! U =
    line(label) &&! indent(body)
  def banner[A, U <: ThisEffect](label: String)(body: A !! U): A !! U =
    val n = label.size
    `do`:
      line.!
      line(s"┌─${"─"*n}─┐").!
      line(s"│ ${label} │").!
      line(s"└─${"─"*n}─┘").!
      body.!
  def tabulate[A, U <: ThisEffect](body: A !! U): A !! U
  def tabulate[A, U <: ThisEffect](label: String)(body: A !! U): A !! U = section(label)(tabulate(body))


type DumpFx = DumpFx.type

case object DumpFx extends Effect[DumpSignature] with DumpSignature:
  final override def line(label: String): Unit !! DumpFx = perform(_.line(label))
  final override def indent[A, U <: DumpFx](body: A !! U): A !! U = perform(_.indent(body))
  final override def tabulate[A, U <: DumpFx](body: A !! U): A !! U = perform(_.tabulate(body))


  def handler = handlers.default

  object handlers:
    val indentStep = "  "

    case object CurrentIndent extends ReaderEffect[String]
    case object LineAccum extends WriterEffectK[Vector, String]
    type CurrentIndent = CurrentIndent.type
    type LineAccum = LineAccum.type

    def raw: impl.ThisHandler.Id[[X] =>> (X, Vector[String]), CurrentIndent] =
      new impl.Proxy[CurrentIndent & LineAccum] with DumpSignature:
        override def line(text: String): Unit !! ThisEffect =
          `do`:
            val indent = CurrentIndent.ask.!
            val lines = text.properSplit('\n').map(x => if x.isEmpty then x else indent + x)
            LineAccum.tells(lines).!

        override def indent[A, U <: ThisEffect](body: A !! U): A !! U =
          CurrentIndent.localModify(_ + indentStep)(body)

        override def tabulate[A, U <: ThisEffect](body: A !! U): A !! U =
          LineAccum.censor: lines =>
            if lines.isEmpty then
              lines
            else
              val (rows, columnCount) =
                val unpadded = lines.map(_.properSplit('\t'))
                val columnCount = unpadded.map(_.size).max
                val padded = unpadded.map(_.padTo(columnCount, ""))
                (padded, columnCount)
              val columnSizes =
                for column <- 0 until columnCount yield
                  rows.map(_.apply(column).size).max
              for cells <- rows yield
                (for (cell, columnSize) <- cells.iterator.zip(columnSizes) yield
                  cell.padTo(columnSize, ' ')
                ).mkString(" ")
          .apply(body)

      .toHandler
      .partiallyProvideWith(LineAccum.handler)


    def default: impl.ThisHandler.IdId[ConfigFx] =
      raw.tapStateEff: lines =>
        `do`:
          ConfigFx.ask.!.dumpFile match
            case None => 
              for line <- lines do
                Console.err.println(line)
            case Some(path) =>
              path.toFile.writeString(lines.mkString("", "\n", "\n"))
      .dropState
      .partiallyProvideWith[ConfigFx](CurrentIndent.handler(""))
