package prosiak.generator.frontend.ast.defn
import prosiak.generator.common.data.OrderedEnum


//// "Wall Of Text" in parser source
final case class Wall(kind: WallKind, lines: Vector[String])


enum WallKind extends OrderedEnum.Simple[WallKind]:
  case Header
  case BodyLexical
  case BodySyntactical

  override def toString: String =
    this match
      case Header          => "%%header"
      case BodyLexical     => "%%body-lexical"
      case BodySyntactical => "%%body-syntactical"


object WallKind:
  def all = Vector(
    Header,
    BodyLexical,
    BodySyntactical,
  )
