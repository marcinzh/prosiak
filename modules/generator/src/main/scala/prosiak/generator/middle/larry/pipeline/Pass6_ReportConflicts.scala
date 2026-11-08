package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import prosiak.generator.common.infra.{LogFx, Warning}
import prosiak.generator.middle.larry.automaton.AmbiguousLR.Table


object Pass6_ReportConflicts:
  def run(table: Table): Unit !! LogFx =
    `do`:
      val s2i = table.states.zipWithIndex.toMap
      for s <- table.states do
        for (t, a) <- s.ambigActions do
          if a.hasConflicts then
            val rs = a.reduces.map(_.rule.toStringNoIns)
            a.mayShift match
              case Some(sh) => Warning.ShiftReduceConflict(s2i(s), t.toString, s2i(sh.state), rs).log.!
              case None => Warning.ReduceReduceConflict(s2i(s), t.toString, rs).log.!

