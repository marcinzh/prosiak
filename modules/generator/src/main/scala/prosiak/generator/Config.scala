package prosiak.generator


final case class Config(
  inputFile: String = "grammar.prosiak",
  outputFile: Option[String] = None,
  dryRun: Boolean = false,
  name: String = "Prosiak",

  dumpFile: Option[String] = None,
  dumpInitialAST: Boolean = false,
  dumpFinalAST: Boolean = false,
  dumpTypes: Boolean = false,
  dumpDeepTypes: Boolean = false,
  dumpRx: Boolean = false,
  dumpRawDFA: Boolean = false,
  dumpFinalDFA: Boolean = false,
  dumpCFG: Boolean = false,
  dumpRawLR: Boolean = false,
  dumpAmbigLR: Boolean = false,
  dumpFinalLR: Boolean = false,

  caseSensitiveKeywords: Boolean = true,
  skipLiteralsInLexis: Boolean = false,
  skipLiteralsInSyntax: Boolean = true,
  doAugmentCfg: Boolean = true,

  //// for devel
  stock: Boolean = false,
  dogfood: Boolean = true,
  elimDead: Boolean = true,
  debug: Boolean = false,
):
  //// for devel
  private[prosiak] def preprocess: Config =
    if stock then
      copy(inputFile = Config.makeStock(inputFile))
    else
      this


object Config:
  val default = Config()

  //// for devel
  private[prosiak] def makeStock(name: String): String =
    s"modules/devel/src/main/scala/prosiak/devel/grammar/$name.prosiak"
