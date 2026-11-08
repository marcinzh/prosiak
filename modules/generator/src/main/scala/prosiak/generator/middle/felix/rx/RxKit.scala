package prosiak.generator.middle.felix.rx
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.DumpFx
import prosiak.generator.common.TextExtensions._
import prosiak.generator.middle.felix.vmachine.Register


final class RxKit(
  val starts: Vector[Rx],
  val registers: Vector[Register],
):
  def dump: Unit !! DumpFx =
    DumpFx.banner("Rx"):
      `do`:
        for (start, index) <- starts.zipWithIndex do
          val prefix = s"%start $index ="
          start.toMultilineString("").properSplit('\n') match
            case Vector(line) => DumpFx.line(s"$prefix $line").!
            case lines =>
              DumpFx.section(prefix):
                `do`:
                  for line <- lines if line.nonEmpty do
                    DumpFx.line(line).!
              .!
          DumpFx.line.!
