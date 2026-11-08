package prosiak.generator.frontend.ast.defn


final case class ConfigMod(name: String, value: ConfigMod.Value):
  override def toString =
    val s = value match
      case ConfigMod.Value.JustInt(x) => x.toString
      case ConfigMod.Value.JustString(x) => x.toString
      case ConfigMod.Value.JustBoolean(x) => x.toString
    s"$name = $s"


object ConfigMod:
  enum Value:
    case JustInt(value: Int)
    case JustString(value: String)
    case JustBoolean(value: Boolean)

    def typ: Type =
      this match
        case JustInt(_) => Type.Int
        case JustString(_) => Type.String
        case JustBoolean(_) => Type.Boolean

  object Value:
    def fromWord(text: String): Value =
      text match
        case "true" => Value.JustBoolean(true)
        case "false" => Value.JustBoolean(false)
        case x => Value.JustString(x)


  enum Type:
    case Int, String, Boolean
