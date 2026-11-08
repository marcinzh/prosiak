package prosiak.app
import prosiak.generator.common.FileExtensions._
import prosiak.generator.Generator


object Main:
  def main(args: Array[String]): Unit =
    ArgParser.parse(args.toSeq) match
      case None => sys.exit(1)
      case Some(config) =>
        val source = config.inputFile.toFile.readString
        val result = Generator.run(source, config)
        result.dropLog match
          case None =>
            result.printLog()
            sys.exit(1)
          case Some(output) =>
            if !config.dryRun then
              config.outputFile match
                case Some(path) =>
                  result.printLog()
                  path.toFile.writeString(output)
                case _ =>
                  println(output)
                  result.printLog()
            sys.exit(0)
