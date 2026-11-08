package prosiak.generator.frontend.ast.defn
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.ast.expr.Expr
import prosiak.generator.frontend.typ.{Type, HasType}
import prosiak.generator.frontend.ast.HasCapturableName

sealed trait Defn extends HasType with HasCapturableName:
  val typeSpec: TypeSpec
  def nameAndTypeToString: String = s"${name}${typeSpec.toStringWithSep}"
  val srcLoc: SrcLoc


final class TokenDefn private (
  override val name: String,
  override val typeSpec: TypeSpec,
  override val typ: Type,
  override val srcLoc: SrcLoc,
) extends Defn:
  override def toString = nameAndTypeToString
  def copy(
    name: String = name,
    typeSpec: TypeSpec = typeSpec,
    typ: Type = typ,
  ): TokenDefn =
    new TokenDefn(
      name = name,
      typeSpec = typeSpec,
      typ = typ,
      srcLoc = srcLoc,
    )


object TokenDefn:
  def apply(
    name: String,
    typeSpec: TypeSpec,
    srcLoc: SrcLoc,
  ): TokenDefn =
    new TokenDefn(
      name = name,
      typeSpec = typeSpec,
      typ = Type.Bottom,
      srcLoc = srcLoc,
    )


final class RuleDefn private(
  override val name: String,
  override val typeSpec: TypeSpec,
  val isTarget: Boolean,
  val isHashtag: Boolean,
  val rhs: Expr,
  override val typ: Type,
  override val srcLoc: SrcLoc,
) extends Defn:
  override def toString: String = s"${nameAndTypeToString} = $rhs"
  def lhsToString: String = s"${if isHashtag then "#" else ""}$name"
  def targetPrefix: String = if isTarget then "%start " else ""
  def deepExpr: Vector[Expr] = rhs.deep
  def deepExprIter: Iterator[Expr] = rhs.deepIter
  def copy(
    name: String = name,
    typeSpec: TypeSpec = typeSpec,
    isTarget: Boolean = isTarget,
    isHashtag: Boolean = isHashtag,
    rhs: Expr = rhs,
    typ: Type = typ,
  ): RuleDefn =
    new RuleDefn(
      name = name,
      typeSpec = typeSpec,
      isTarget = isTarget,
      isHashtag = isHashtag,
      rhs = rhs,
      typ = typ,
      srcLoc = srcLoc,
    )


object RuleDefn:
  def apply(
    name: String,
    typeSpec: TypeSpec,
    isTarget: Boolean,
    isHashtag: Boolean,
    rhs: Expr,
    srcLoc: SrcLoc,
  ): RuleDefn =
    new RuleDefn(
      name = name,
      typeSpec = typeSpec,
      isTarget = isTarget,
      isHashtag = isHashtag,
      rhs = rhs,
      typ = Type.Bottom,
      srcLoc = srcLoc,
    )
