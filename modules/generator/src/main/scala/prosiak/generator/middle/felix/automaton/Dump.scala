package prosiak.generator.middle.felix.automaton
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.TextExtensions._
import prosiak.generator.common.infra.DumpFx


object Dump:
  def apply(thiz: RawDFA.Table): Unit !! DumpFx =
    val s2i = thiz.states.zipWithIndex.toMap
    extension (s: RawDFA.State) def index = s2i(s)
    DumpFx.banner(s"RawDFA"):
      `do`:
        DumpFx.section(s"Statistics:"):
          `do`:
            DumpFx.line(s"State count = ${thiz.states.size}").!
            DumpFx.line(s"Target count = ${thiz.targets.size}").!
        .!
        DumpFx.line.!
        DumpFx.line(s"Halt state = ${thiz.halt.index}").!
        DumpFx.line.!
        DumpFx.section(s"Targets:"):
          `do`:
            for (t, ti) <- thiz.targets.zipWithIndex do
              DumpFx.section(s"Target $ti:"):
                `do`:
                  DumpFx.line(s"Start state = ${t.start.index}").!
                  DumpFx.line(s"Recovery state = ${t.recovery.index}").!
                  DumpFx.line.!
              .!
        .!
        DumpFx.line.!
        DumpFx.section(s"States:"):
          `do`:
            for s <- thiz.states do
              DumpFx.section(s"State #${s.index}:"):
                `do`:
                  s.source match
                    case None => DumpFx.line(s"No source").!
                    case Some(source) => DumpFx.line(s"Source = ${source.toMultilineString("  ")}").!
                  if s.transitions.isEmpty then
                    DumpFx.line(s"No transitions.").!
                  else
                    DumpFx.tabulate(s"Transitions:"):
                      `do`:
                        for t <- s.transitions do
                          DumpFx.line(s"#${t.to.index}\t<- ${t.on}\t ${t.action}").!
                    .!
              .!
              if s != thiz.states.last then
                DumpFx.line.!
        .!


  def apply(thiz: FinalDFA.Table): Unit !! DumpFx =
    val decoder = thiz.codec.abbreviated
    DumpFx.banner(s"FinalDFA"):
      `do`:
        DumpFx.line(s"State count = ${thiz.states.size}").!
        DumpFx.line(s"Action count = ${thiz.actions.size}").!
        DumpFx.line(s"Char class count = ${thiz.codec.classCount}").!
        DumpFx.line.!
        DumpFx.section(s"States:"):
          `do`:
            for (s, si) <- thiz.states.zipWithIndex do
              DumpFx.tabulate(s"State #${si}:"):
                `do`:
                  for (t, ti) <- s.transitions.zipWithIndex do
                    val c = thiz.codec.decoder(ti)
                    val a = thiz.actions(t.action)
                    DumpFx.line(s"$c\t-> #${t.to}\t $a").!
              .!
              if si != thiz.states.size - 1 then
                DumpFx.line.!
        .!
