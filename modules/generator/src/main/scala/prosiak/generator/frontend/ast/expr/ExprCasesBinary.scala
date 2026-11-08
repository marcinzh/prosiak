package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.ast.action.Action
import prosiak.generator.frontend.typ.Type
import BaseExpr._


object Lookahead:
  def apply(lhs: Expr, rhs: Expr, srcLoc: SrcLoc): Lookahead = new Lookahead(lhs, rhs, srcLoc, Type.Bottom)
  def unapply(x: Lookahead) = x.unap

object Sep:
  def apply(lhs: Expr, rhs: Expr, srcLoc: SrcLoc): Sep = new Sep(lhs, rhs, srcLoc, Type.Bottom)
  def unapply(x: Sep) = x.unap

object RepSep:
  def apply(lhs: Expr, rhs: Expr, times: Times, srcLoc: SrcLoc): RepSep = new RepSep(lhs, rhs, times, srcLoc, Type.Bottom)
  def unapply(x: RepSep) = x.unap


final class Lookahead private (
  override val lhs: Expr,
  override val rhs: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Binary:
  override def precedence = Precedences.Lookahead.ordinal
  override def op = "\\"
  override def doCopyWithArg(x: Expr, y: Expr) = new Lookahead(x, y, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Lookahead(lhs, rhs, srcLoc, t)


final class Sep private (
  override val lhs: Expr,
  override val rhs: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Binary with DesugarableExpr:
  override def precedence = Precedences.Sep.ordinal
  override def op = "/"
  override def doCopyWithArg(x: Expr, y: Expr) = new Sep(x, y, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Sep(lhs, rhs, srcLoc, t)


final class RepSep private (
  override val lhs: Expr,
  override val rhs: Expr,
  val times: Times,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Binary:
  override def precedence = Precedences.Postfix.ordinal
  override def op = sys.error("impossible")
  override def doCopyWithArg(x: Expr, y: Expr) = new RepSep(x, y, times, srcLoc, typ)
  override def doCopyWithType(t: Type) = new RepSep(lhs, rhs, times, srcLoc, t)
  def maySep = if (rhs.isInstanceOf[Epsilon]) None else Some(rhs)
  override def toString = resugar.toString
  private def resugar =
    val maySep = if rhs.isInstanceOf[Epsilon] then None else Some(rhs)
    val arg = if maySep.isDefined then Sep(lhs, rhs, rhs.srcLoc) else lhs  
    Rep(arg, times, srcLoc)
