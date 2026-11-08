package prosiak.app
import java.io.File
import scopt.OParser
import prosiak.generator.Config


object ArgParser:
  def parse(args: Seq[String], config: Config = Config()): Option[Config] =
    OParser.parse(parser, args, config).map(_.preprocess)

  private val builder = OParser.builder[Config]

  private val parser =
    import builder._
    OParser.sequence(
      programName("prosiak"),
      head("prosiak", "0.1.0"),
      help("help").text("prints this usage text"),
      opt[String]('n', "name")
        .optional().text("name of the generated parser")
        .action((x, acc) => acc.copy(name = x)),
      opt[Unit]('d', "dry-run")
        .optional().text("don't write the generated parser")
        .action((x, acc) => acc.copy(dryRun = true)),
      opt[File]('f', "dump-file")
        .optional().text("set file to write dumps to (defult: stderr)")
        .action((x, acc) => acc.copy(dumpFile = Some(x.toString))),
      opt[Unit]("dump-initial-ast")
        .optional().text("dump initial AST")
        .action((x, acc) => acc.copy(dumpInitialAST = true)),
      opt[Unit]("dump-final-ast")
        .optional().text("dump final AST")
        .action((x, acc) => acc.copy(dumpFinalAST = true)),
      opt[Unit]("dump-types")
        .optional().text("dump types")
        .action((x, acc) => acc.copy(dumpTypes = true)),
      opt[Unit]("dump-deep-types")
        .optional().text("dump deep types")
        .action((x, acc) => acc.copy(dumpDeepTypes = true)),
      opt[Unit]("dump-rx")
        .optional().text("dump Rx")
        .action((x, acc) => acc.copy(dumpRx = true)),
      opt[Unit]("dump-raw-dfa")
        .optional().text("dump RawDFA table")
        .action((x, acc) => acc.copy(dumpRawDFA = true)),
      opt[Unit]("dump-final-dfa")
        .optional().text("dump FinalDFA table")
        .action((x, acc) => acc.copy(dumpFinalDFA = true)),
      opt[Unit]("dump-cfg")
        .optional().text("dump CFG")
        .action((x, acc) => acc.copy(dumpCFG = true)),
      opt[Unit]("dump-raw-lr")
        .optional().text("dump RawLR table")
        .action((x, acc) => acc.copy(dumpRawLR = true)),
      opt[Unit]("dump-ambig-lr")
        .optional().text("dump AmbigLR table")
        .action((x, acc) => acc.copy(dumpAmbigLR = true)),

      arg[File]("<input-file>")
        .required().text("grammar input file (required)")
        .action((x, acc) => acc.copy(inputFile = x.toString))
        .validate: file =>
          if file.exists() then
            success
          else
            // for devel
            val stockFile = File(Config.makeStock(file.getPath))
            if stockFile.exists() then
              success
            else
              failure(s"Input file '${file.getPath}' does not exist")
        ,
      arg[File]("<output-file>")
        .optional().text("output file path (default: stdout)")
        .action((x, acc) => acc.copy(outputFile = Some(x.toString))),

      // for devel
      opt[Unit]('s', "stock")
        .optional()
        .optional().text("<devel>")
        .action((x, acc) => acc.copy(stock = true)),
      opt[Unit]("dogfood")
        .optional().text("<devel>")
        .action((x, acc) => acc.copy(dogfood = true)),
      opt[Unit]("debug")
        .optional().text("<devel>")
        .action((x, acc) => acc.copy(debug = true)),
      opt[Boolean]("elim-dead")
        .optional().text("<devel>")
        .action((x, acc) => acc.copy(elimDead = x)),
    )
