package prosiak.generator.common.infra
import sourcecode.{File, Line}
import turbolift.!!
import turbolift.effects.IO
import turbolift.data.Exceptions.Unhandled
import prosiak.generator.SrcLoc


final class Invalid private (val msg: String, val srcLocOpt: Option[SrcLoc]) extends RuntimeException(msg: String)

object Invalid:
  private def make(srcLocOpt: Option[SrcLoc])(using file: File, line: Line): Nothing =
    val file2 =
      val a = file.value
      val b = "modules/generator/src/main/scala/"
      a.drop(a.indexOfSlice(b) + b.length)
    val msg = s"Validation defect at ${file2}:${line.value}."
    throw new Invalid(msg, srcLocOpt)

  def apply(srcLoc: SrcLoc)(using file: File, line: Line): Nothing = make(Some(srcLoc))
  def apply()(using file: File, line: Line): Nothing = make(None)

  def handle[A, U](comp: A !! U): A !! (U & LogFx & IO) =
    IO.catchSomeEff(comp):
      case u: Unhandled if u.getCause.isInstanceOf[Invalid] =>
        val i = u.getCause.asInstanceOf[Invalid]
        LogFx.oneError(Error.Other(i.msg, i.srcLocOpt))
