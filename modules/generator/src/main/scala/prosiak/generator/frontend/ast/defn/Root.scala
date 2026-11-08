package prosiak.generator.frontend.ast.defn
import prosiak.generator.common.MiscExtensions._


final case class Root(
  val lexicalStage: Stage,
  val syntacticalStage: Stage,
  val keywords: Vector[String],
  val tokens: Vector[TokenDefn],
  val configMods: Vector[ConfigMod],
  val walls: Vector[Wall],
):
  def stages = Vector(lexicalStage, syntacticalStage)
  lazy val tokensByName = tokens.map(x => x.name -> x).toMapSafe
  lazy val wallsByKind: Map[WallKind, Wall] = walls.map(x => x.kind -> x).toMapSafe
  def dump(label: String) = Dump(this, label)
  def dumpTypes = Dump.dumpTypes(this)
  def dumpTypesDeep = Dump.dumpTypesDeep(this)


object Root:
  def apply(
    lexicalStage: Stage,
    syntacticalStage: Stage,
    tokens: Vector[TokenDefn],
    configMods: Vector[ConfigMod],
    walls: Vector[Wall],
  ): Root =
    Root(
      lexicalStage = lexicalStage,
      syntacticalStage = syntacticalStage,
      keywords = Vector(),
      tokens = tokens,
      configMods = configMods,
      walls = walls,
    )
