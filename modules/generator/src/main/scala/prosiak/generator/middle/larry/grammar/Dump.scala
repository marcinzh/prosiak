package prosiak.generator.middle.larry.grammar
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.DumpFx


object Dump:
  def apply(cfg: CFG): Unit !! DumpFx =
    DumpFx.banner(s"CFG"):
      `do`:
        DumpFx.section(s"Statistics:"):
          `do`:
            DumpFx.line(s"${cfg.rules.size} rules").!
            DumpFx.line(s"${cfg.nonTerminals.size} non-terminals").!
            DumpFx.line(s"${cfg.terminals.size} terminals").!
        .!
        DumpFx.section(s"Targets:"):
          `do`:
            for target <- cfg.targets do
              DumpFx.line(target.toString).!
        .!
        DumpFx.section(s"Rules:"):
          `do`:
            for rule <- cfg.rules do
              DumpFx.line(rule.toStringNoIns).!
        .!
