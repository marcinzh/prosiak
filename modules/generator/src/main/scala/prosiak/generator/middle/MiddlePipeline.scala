package prosiak.generator.middle
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.{ConfigFx, LogFx, DumpFx}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.middle.felix.FelixPipeline
import prosiak.generator.middle.felix.automaton.FinalDFA
import prosiak.generator.middle.larry.LarryPipeline
import prosiak.generator.middle.larry.automaton.FinalLR
import prosiak.generator.middle.larry.grammar.CFG


object MiddlePipeline:
  def run(root: Root): (FinalDFA.Table, CFG, FinalLR.Table) !! (ConfigFx & LogFx & DumpFx) =
    `do`:
      val ((_, dfa), (cfg, _, _, lr)) =
        (FelixPipeline.run(root) *! LarryPipeline.run(root)).!
      (dfa, cfg, lr)
