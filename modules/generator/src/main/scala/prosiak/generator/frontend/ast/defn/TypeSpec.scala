package prosiak.generator.frontend.ast.defn
import prosiak.generator.frontend.ast.action.Code
import prosiak.generator.frontend.typ.Type


//@#@TODO add SrcLoc
type TypeSpec = Option[Type]

object TypeSpec:
  def apply(t: Type): TypeSpec = Some(t)
  def apply(c: Code): TypeSpec = Some(Type.fromString(c.justText))
