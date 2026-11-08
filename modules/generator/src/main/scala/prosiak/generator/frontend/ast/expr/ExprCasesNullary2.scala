package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.common.TextExtensions._
import prosiak.generator.frontend.ast.HasCapturableName
import prosiak.generator.frontend.typ.Type
import BaseExpr._


object SymRef:
  def unapply(x: SymRef) = Some(x.name)

  object Plain:
    def apply(name: String, srcLoc: SrcLoc): SymRef = new SymRef(name, isHashtag = false, srcLoc, Type.Bottom)
    def unapply(x: SymRef) = if !x.isHashtag then Some(x.name) else None

  object Hashtag:
    def apply(name: String, srcLoc: SrcLoc): SymRef = new SymRef(name, isHashtag = true, srcLoc, Type.Bottom)
    def unapply(x: SymRef) = if x.isHashtag then Some(x.name) else None


object StrLit:
  def apply(
    text: String,
    caseSensitive: Boolean,
    srcLoc: SrcLoc,
  ): StrLit = new StrLit(text, caseSensitive, srcLoc, Type.Bottom)
  def unapply(x: StrLit) = Some(x.text)


object CharSet:
  def apply(
    items: Vector[CharSetItem],
    negated: Boolean,
    srcLoc: SrcLoc,
  ): CharSet = new CharSet(items, negated, srcLoc, Type.Bottom)
  def unapply(x: CharSet) = Some(x.items)


final class SymRef private (
  override val name: String,
  val isHashtag: Boolean,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Nullary with HasCapturableName:
  override def toString = if isHashtag then s"#$name" else name
  override def doCopyWithType(t: Type) = new SymRef(name, isHashtag, srcLoc, t)


final class StrLit private (
  val text: String,
  val caseSensitive: Boolean,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Nullary:
  override def toString: String =
    val c = if caseSensitive then "" else "%"
    s"$c\"${text.escape}\""
  override def doCopyWithType(t: Type) = new StrLit(text, caseSensitive, srcLoc, t)


final class CharSet private (
  val items: Vector[CharSetItem],
  val negated: Boolean,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Nullary with NonSyntacticalExpr:
  override def toString: String =
    val x = if negated then "~" else ""
    s"$x'${items.mkString(" ")}'"
  override def doCopyWithType(t: Type) = new CharSet(items, negated, srcLoc, t)
