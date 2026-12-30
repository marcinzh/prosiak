package prosiak.makro
import scala.quoted.*
import dotty.tools.dotc.ast.untpd
import dotty.tools.dotc.core.Contexts.{Context => DottyContext}
import dotty.tools.dotc.util.SourceFile
import dotty.tools.dotc.parsing.Parsers.Parser


object ScalaParser:
  //// Desperate attempt to restore Scala 2.x functionality of
  //// scala.reflect.macros.blackbox.Context.parse()
  def parseAsBlock(using q: Quotes)(source: String): q.reflect.Term =
    val qctx = q.asInstanceOf[scala.quoted.runtime.impl.QuotesImpl]
    given dctx: DottyContext = qctx.ctx

    val sourceFile = SourceFile.virtual("<prosiak_generated>", source)
    val stats = new Parser(sourceFile)(using dctx).blockStatSeq()

    val block = stats match
      case Nil => untpd.Block(Nil, untpd.EmptyTree)
      case _   => untpd.Block(stats.init, stats.last)

    dctx.typer.typed(block).asInstanceOf[q.reflect.Term]
