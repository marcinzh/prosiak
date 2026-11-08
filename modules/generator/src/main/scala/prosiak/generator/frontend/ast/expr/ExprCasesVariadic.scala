package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.ast.action.Action
import prosiak.generator.frontend.typ.Type
import BaseExpr._


object Jux:
  def apply(args: Vector[Expr], srcLoc: SrcLoc): Jux = new Jux(args, srcLoc, Type.Bottom)
  def unapply(x: Jux) = x.unap

object Or:
  def apply(args: Vector[Expr], srcLoc: SrcLoc): Or = new Or(args, srcLoc, Type.Bottom)
  def unapply(x: Or) = x.unap

object And:
  def apply(args: Vector[Expr], srcLoc: SrcLoc): And = new And(args, srcLoc, Type.Bottom)
  def unapply(x: And) = x.unap

object JuxArrow:
  def apply(args: Vector[Expr], action: Action, srcLoc: SrcLoc): JuxArrow = new JuxArrow(args, action, srcLoc, Type.Bottom)
  def unapply(x: JuxArrow) = Some((x.args, x.action))


final class Jux private (
  override val args: Vector[Expr],
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Variadic with DesugarableExpr:
  override def precedence = Precedences.Jux.ordinal
  override def toString = if args.isEmpty then "()" else bargs(" ")
  override def doCopyWithArgs(xs: Vector[Expr]) = new Jux(xs, srcLoc, typ)
  override def doCopyWithType(t: Type): Expr = new Jux(args, srcLoc, t)


final class Or private (
  override val args: Vector[Expr],
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Variadic:
  override def precedence = Precedences.Or.ordinal
  override def toString = if args.isEmpty then "%never" else bargs(" | ")
  override def doCopyWithArgs(xs: Vector[Expr]) = new Or(xs, srcLoc, typ)
  override def doCopyWithType(t: Type): Expr = new Or(args, srcLoc, t)


final class And private (
  override val args: Vector[Expr],
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Variadic:
  override def precedence = Precedences.And.ordinal
  override def toString = if args.isEmpty then "%always" else bargs(" & ")
  override def doCopyWithArgs(xs: Vector[Expr]) = new And(xs, srcLoc, typ)
  override def doCopyWithType(t: Type): Expr = new And(args, srcLoc, t)


final class JuxArrow private (
  override val args: Vector[Expr],
  val action: Action,
  override val srcLoc: SrcLoc,
  override val typ: Type,
) extends Variadic:
  override def precedence = Precedences.Jux.ordinal
  override def toString = resugar.toString
  override def doCopyWithArgs(xs: Vector[Expr]) = new JuxArrow(xs, action, srcLoc, typ)
  override def doCopyWithType(t: Type): Expr = new JuxArrow(args, action, srcLoc, t)
  private def resugar =
    val arg = if args.size == 1 then args.head else Jux(args, args.headOption.map(_.srcLoc).getOrElse(srcLoc))
    Arrow(arg, action, srcLoc)
