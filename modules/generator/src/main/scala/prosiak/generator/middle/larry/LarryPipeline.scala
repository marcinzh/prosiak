package prosiak.generator.middle.larry
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.{LogFx, ConfigFx, DumpFx}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.middle.larry.grammar.CFG
import prosiak.generator.middle.larry.automaton.{RawLR, AmbiguousLR, FinalLR}
import prosiak.generator.middle.larry.pipeline._


object LarryPipeline:
  def run(root: Root): (CFG, RawLR.Table, AmbiguousLR.Table, FinalLR.Table) !! (LogFx & ConfigFx & DumpFx) =    `do`:
      val cfg = Pass1_Interpret.run(root).!

      if ConfigFx.ask.!.dumpCFG then
        cfg.dump.!

      val (rawLR, dotKit) = Pass2_Build.run(cfg)

      if ConfigFx.ask.!.dumpRawLR then
        rawLR.dump.!

      val lookaheads = Pass3_Lookahead.run(cfg, dotKit, rawLR)
      val rawLR2 = Pass4_Annotate.run(rawLR, lookaheads)
      val ambigLR = Pass5_Ambiguous.run(rawLR2)
      Pass6_ReportConflicts.run(ambigLR).!

      if ConfigFx.ask.!.dumpAmbigLR then
        ambigLR.dump.!

      val finalLR = Pass7_Tabulate.run(ambigLR, cfg)

      // if ConfigFx.ask.!.dumpFinalLR then
      //   finalLR.dump.!

      (cfg, rawLR2, ambigLR, finalLR)


  //// Partial pipelines used in tests

  def justLR(root: Root): RawLR.Table !! (LogFx & ConfigFx) =
    `do`:
      val cfg = Pass1_Interpret.run(root).!
      val (rawLR, dotKit) = Pass2_Build.run(cfg)
      val lookaheads = Pass3_Lookahead.run(cfg, dotKit, rawLR)
      Pass4_Annotate.run(rawLR, lookaheads)


  def justCFG(root: Root): CFG !! (LogFx & ConfigFx) =
    ConfigFx.localModify(_.copy(doAugmentCfg = false)):
      Pass1_Interpret.run(root)
  
