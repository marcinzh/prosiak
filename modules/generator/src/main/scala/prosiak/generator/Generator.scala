package prosiak.generator
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.{ConfigFx, LogFx, DumpFx, Invalid, Error, Warning}
import prosiak.generator.frontend.FrontendPipeline
import prosiak.generator.middle.MiddlePipeline
import prosiak.generator.middle.larry.grammar.CFG
import prosiak.generator.middle.larry.automaton.RawLR.Table
import prosiak.generator.middle.larry.LarryPipeline
import prosiak.generator.backend.BackendPipeline


/** The core API of Prosiak. */
object Generator:
  /** Run the parser generator.
    *
    * @param source The grammar definition
    * @param config Optional configuration
   */
  def run(source: String, config: Config = Config.default): Result =
    Invalid.handle(entirePipeline(source))
    .handleWith(LogFx.mainHandler)
    .handleWith(DumpFx.handler)
    .handleWith(ConfigFx.handler(config))
    .runIO

  /** Internal. Effects remain unhandled.
    *
    * To have the effects handled, use [[run]] instead.
    */
  def entirePipeline(source: String): String !! (ConfigFx & LogFx & DumpFx) =
    FrontendPipeline.run(source): root =>
      `do`:
        val (dfa, cfg, lr) = MiddlePipeline.run(root).!
        BackendPipeline.run(root, dfa, cfg, lr).!


  //----------------------------------
  // Partial pipelines used in tests
  //----------------------------------


  /** Internal. Runs partial pipeline. */
  def justLog(source: String): (Vector[Error], Vector[Warning]) =
    entirePipeline(source)
    .handleWith(LogFx.validationHandler)
    .handleWith(DumpFx.handler)
    .handleWith(ConfigFx.handler(Config.default))
    .run

  /** Internal. Runs partial pipeline. */
  def justCFG(source: String): CFG =
    FrontendPipeline.run(source): root =>
      LarryPipeline.justCFG(root)
    .handleWith(LogFx.testHandler)
    .handleWith(DumpFx.handler)
    .handleWith(ConfigFx.handler(Config.default))
    .run

  /** Internal. Runs partial pipeline. */
  def justLR(source: String): Table =
    FrontendPipeline.run(source): root =>
      LarryPipeline.justLR(root)
    .handleWith(LogFx.testHandler)
    .handleWith(DumpFx.handler)
    .handleWith(ConfigFx.handler(Config.default))
    .run
