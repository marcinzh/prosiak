package prosiak.generator.middle.felix
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.{ConfigFx, LogFx, DumpFx}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.middle.felix.rx.RxKit
import prosiak.generator.middle.felix.automaton.FinalDFA
import prosiak.generator.middle.felix.normalizer.Normalizer
import prosiak.generator.middle.felix.pipeline._


object FelixPipeline:
  def run(root: Root): (RxKit, FinalDFA.Table) !! (ConfigFx & LogFx & DumpFx) =
    `do`:
      val (rxKit, rawDFA) =
        `do`:
          val rxKit = Pass1_Interpret.run(root).!

          if ConfigFx.ask.!.dumpRx then
            rxKit.dump.!

          val rawDFA = Pass2_Build.run(rxKit).!

          if ConfigFx.ask.!.dumpRawDFA then
            rawDFA.dump.!

          (rxKit, rawDFA)
        .handleWith(Normalizer.handler).!


      val codec = Pass3_Classify.run(rawDFA)
      val finalDFA = Pass4_Tabulate.run(rawDFA, codec, rxKit.registers)

      if ConfigFx.ask.!.dumpFinalDFA then
        finalDFA.dump.!

      (rxKit, finalDFA)
