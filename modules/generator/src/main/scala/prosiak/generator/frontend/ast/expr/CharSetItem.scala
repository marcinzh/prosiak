package prosiak.generator.frontend.ast.expr
import prosiak.generator.common.data.character.CodePoint


enum CharSetItem:
  case One(value: CodePoint)
  case Range(min: CodePoint, max: CodePoint)

  override def toString =
    this match
      case One(a) => a.escapeCSI
      case Range(a, b) => s"${a.escapeCSI}..${b.escapeCSI}"
