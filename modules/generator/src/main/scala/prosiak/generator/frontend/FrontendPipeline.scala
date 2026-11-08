package prosiak.generator.frontend
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.Config
import prosiak.generator.common.infra.{ConfigFx, LogFx, DumpFx}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.frontend.metaparser.MetaParser
import prosiak.generator.frontend.pipeline._


object FrontendPipeline:
  def run[A, U <: (ConfigFx & LogFx & DumpFx)](source: String)(body: Root => A !! U): A !! U =
    `do`:
      val (root0, config) = runPart1(source).!
      ConfigFx.localPut(config):
        `do`:
          val root1 = runPart2(root0).!
          body(root1).!
      .!


  private def runPart1(source: String): (Root, Config) !! (ConfigFx & LogFx) =
    `do`:
      val root = MetaParser.run(source).!
      LogFx.barrier.!

      val config = Pass00_Configure.run(root).!
      LogFx.barrier.!
      (root, config)


  private def runPart2(root0: Root): Root !! (ConfigFx & LogFx & DumpFx) =
    `do`:
      val root1 = Pass01_Preprocess.run(root0).!
      LogFx.barrier.!

      if ConfigFx.ask.!.dumpInitialAST then
        root1.dump("Initial AST").!

      //// Required for `stage.rulesByName` & `root.tokensByName` to work
      val () = (
        Pass02_DetectUndefined.run(root1) &!
        Pass03_DetectAmbiguous.run(root1)
      ).!
      LogFx.barrier.!


      val root2 = (
        Pass04_DetectRecursive.run(root1) &!
        Pass05_DetectInconsistent.run(root1) &!
        Pass06_ValidateActions.run(root1) &!
        Pass07_ValidateJumps.run(root1) &!
        Pass08_TreeShake.run(root1)
      ).!
      LogFx.barrier.!

      val _ = (
        Pass09_ValidateStageSpecific.run(root2) &!
        Pass10_ValidateContextual.run(root2)
      ).!
      LogFx.barrier.!

      //// TreeShake must happen before token inference

      val root3 = Pass11_DesugarImplicitEmitters.run(root2).!
      LogFx.barrier.!

      val root4 = Pass12_InferTokens.run(root3).!
      LogFx.barrier.!

      val root5 = Pass13_DesugarExprs.run(root4).!
      LogFx.barrier.!

      val root6 = (
        Pass14_ValidateDesugared.run(root5) &!
        Pass15_ValidateContextualPart2.run(root5) &!
        Pass16_InferTypes.run(root5)
      ).!

      if ConfigFx.ask.!.dumpFinalAST then
        root6.dump("Final AST").!

      if ConfigFx.ask.!.dumpTypes then
        root6.dumpTypes.!

      if ConfigFx.ask.!.dumpDeepTypes then
        root6.dumpTypesDeep.!

      root6
