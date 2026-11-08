package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.Config
import prosiak.generator.common.infra.{ConfigFx, LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, ConfigMod}


object Pass00_Configure:
  def run(root: Root): Config !! (ConfigFx & LogFx) =
    `do`:
      (for mod <- root.configMods yield
        registry.get(mod.name) match
          case None => Error.InvalidConfigModName(mod.name).log.!; nop
          case Some(f) => f.lift(mod.value) match
            case None => Error.InvalidConfigModType(mod.value.typ.toString).log.!; nop
            case Some(g) => g
      )
      .foldLeft(ConfigFx.ask.!)((config, mod) => mod(config))


  private val nop = (x: Config) => x

  private val registry: Map[String, PartialFunction[ConfigMod.Value, Config => Config]] =
    import ConfigMod.Value.{JustString => S, JustBoolean => B}
    Map(
      ("name",                  { case S(x) => _.copy(name = x) }),
      ("debug",                 { case B(x) => _.copy(debug = x) }),
      ("dogfood",               { case B(x) => _.copy(dogfood = x) }),
      ("caseSensitiveKeywords", { case B(x) => _.copy(caseSensitiveKeywords = x) }),
      ("skipLiteralsInLexis",   { case B(x) => _.copy(skipLiteralsInLexis = x) }),
      ("skipLiteralsInSyntax",  { case B(x) => _.copy(skipLiteralsInSyntax = x) }),
      ("dumpFile",              { case S(x) => _.copy(dumpFile = if x.isEmpty then None else Some(x)) }),
      ("dumpInitialAST",        { case B(x) => _.copy(dumpInitialAST = x) }),
      ("dumpFinalAST",          { case B(x) => _.copy(dumpFinalAST = x) }),
      ("dumpTypes",             { case B(x) => _.copy(dumpTypes = x) }),
      ("dumpDeepTypes",         { case B(x) => _.copy(dumpDeepTypes = x) }),
      ("dumpRx",                { case B(x) => _.copy(dumpRx = x) }),
      ("dumpRawDFA",            { case B(x) => _.copy(dumpRawDFA = x) }),
      ("dumpFinalDFA",          { case B(x) => _.copy(dumpFinalDFA = x) }),
      ("dumpCFG",               { case B(x) => _.copy(dumpCFG = x) }),
      ("dumpRawLR",             { case B(x) => _.copy(dumpRawLR = x) }),
      ("dumpAmbigLR",           { case B(x) => _.copy(dumpAmbigLR = x) }),
      ("dumpFinalLR",           { case B(x) => _.copy(dumpFinalLR = x) }),
    )