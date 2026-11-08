package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.typ.Type
import BaseExpr._


object Eof:
  def apply(srcLoc: SrcLoc): Eof = new Eof(srcLoc, Type.Bottom)
  def unapply(x: Eof) = true

object Epsilon:
  def apply(srcLoc: SrcLoc): Epsilon = new Epsilon(srcLoc, Type.Bottom)
  def unapply(x: Epsilon) = true

object Wildcard:
  def apply(srcLoc: SrcLoc): Wildcard = new Wildcard(srcLoc, Type.Bottom)
  def unapply(x: Wildcard) = true

object Keywords:
  def apply(srcLoc: SrcLoc): Keywords = new Keywords(srcLoc, Type.Bottom)
  def unapply(x: Keywords) = true 


final class Eof private (override val srcLoc: SrcLoc, override val typ: Type) extends Nullary with NonSyntacticalExpr:
  override def toString = "%eof"
  override def doCopyWithType(t: Type) = new Eof(srcLoc, t)

//// Currently only used for trivial RepSep
final class Epsilon private (override val srcLoc: SrcLoc, override val typ: Type) extends Nullary:
  override def toString = "%epsilon"
  override def doCopyWithType(t: Type) = new Epsilon(srcLoc, t)

final class Wildcard private (override val srcLoc: SrcLoc, override val typ: Type) extends Nullary with NonSyntacticalExpr:
  override def toString = "_"
  override def doCopyWithType(t: Type) = new Wildcard(srcLoc, t)

final class Keywords private (override val srcLoc: SrcLoc, override val typ: Type) extends Nullary with DesugarableExpr:
  override def toString = "%keyword"
  override def doCopyWithType(t: Type) = new Keywords(srcLoc, t)
