package prosiak.generator.backend.combine
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.ConfigFx
import prosiak.generator.frontend.ast.defn.{Root, WallKind}
import prosiak.generator.backend.common.TokenDictionary
import prosiak.generator.backend.common.patch.Patch


object Make:
  def apply(
    root: Root,
    td: TokenDictionary,
    lexicalParts: (Patch, Patch),
    syntacticalParts: (Patch, Patch),
  ): Patch !! ConfigFx =
    `do`:
      Template(
        className = ConfigFx.ask.!.name,
        resultType = root.syntacticalStage.targets.head.typ,
        lexicalObjectPart = lexicalParts._1,
        lexicalClassPart = lexicalParts._2,
        syntacticalObjectPart = syntacticalParts._1,
        syntacticalClassPart = syntacticalParts._2,
        header = root.wallsByKind(WallKind.Header),
      )
