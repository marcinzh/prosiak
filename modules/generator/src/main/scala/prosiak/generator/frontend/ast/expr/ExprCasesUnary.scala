package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.ast.action.Action
import prosiak.generator.frontend.typ.Type
import BaseExpr._


object CaptureSlice:
  def apply(arg: Expr, srcLoc: SrcLoc): CaptureSlice = new CaptureSlice(arg, srcLoc, Type.Bottom)
  def unapply(x: CaptureSlice) = x.unap

object Decapture:
  def apply(arg: Expr, srcLoc: SrcLoc): Decapture = new Decapture(arg, srcLoc, Type.Bottom)
  def unapply(x: Decapture) = x.unap

object Arrow:
  def apply(arg: Expr, action: Action, srcLoc: SrcLoc): Arrow = new Arrow(arg, action, srcLoc, Type.Bottom)
  def unapply(x: Arrow) = Some((x.arg, x.action))

object Not:
  def apply(arg: Expr, srcLoc: SrcLoc): Not = new Not(arg, srcLoc, Type.Bottom)
  def unapply(x: Not) = x.unap

object Opt:
  def apply(arg: Expr, srcLoc: SrcLoc): Opt = new Opt(arg, srcLoc, Type.Bottom)
  def unapply(x: Opt) = x.unap

object Rep:
  def apply(arg: Expr, times: Times, srcLoc: SrcLoc): Rep = new Rep(arg, times, srcLoc, Type.Bottom)
  def unapply(x: Rep) = x.unap


final class CaptureSlice private (
  override val arg: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary with NonSyntacticalExpr:
  override def precedence = Precedences.Nullary.ordinal
  override def toString = s"[$arg]"
  override def doCopyWithArg(x: Expr) = new CaptureSlice(x, srcLoc, typ)
  override def doCopyWithType(t: Type) = new CaptureSlice(arg, srcLoc, t)


final class Decapture private (
  override val arg: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary:
  override def precedence = Precedences.Nullary.ordinal
  override def toString = s"<$arg>"
  override def doCopyWithArg(x: Expr) = new Decapture(x, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Decapture(arg, srcLoc, t)


final class Arrow private (
  override val arg: Expr,
  val action: Action,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary with DesugarableExpr:
  override def precedence = Precedences.Arrow.ordinal
  override def toString = s"$barg -> $action"
  override def doCopyWithArg(x: Expr) = new Arrow(x, action, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Arrow(arg, action, srcLoc, t)
  def copy(
    arg: Expr = arg,
    action: Action = action,
    srcLoc: SrcLoc = srcLoc,
    typ: Type = typ,
  ): Arrow = new Arrow(arg, action, srcLoc, typ)


final class Not private (
  override val arg: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary:
  override def toString = s"!$barg"
  override def precedence = Precedences.Prefix.ordinal
  override def doCopyWithArg(x: Expr) = new Not(x, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Not(arg, srcLoc, t)


final class Opt private (
  override val arg: Expr,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary:
  override def toString = s"$barg?"
  override def precedence = Precedences.Postfix.ordinal
  override def doCopyWithArg(x: Expr) = new Opt(x, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Opt(arg, srcLoc, t)


final class Rep private (
  override val arg: Expr,
  val times: Times,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Unary with DesugarableExpr:
  override def precedence = Precedences.Postfix.ordinal
  override def toString = s"$barg$times"
  override def doCopyWithArg(x: Expr) = new Rep(x, times, srcLoc, typ)
  override def doCopyWithType(t: Type) = new Rep(arg, times, srcLoc, t)
