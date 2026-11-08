package prosiak.generator.frontend.ast.expr
import prosiak.generator.SrcLoc
import prosiak.generator.common.data.HasPrecedence
import prosiak.generator.frontend.typ.HasCopyWithType


sealed trait Expr extends HasPrecedence[Expr] with HasCopyWithType[Expr]:
  def argsIter: Iterator[Expr] = args.iterator
  def args: Vector[Expr] = argsIter.toVector
  final def deepIter: Iterator[Expr] = Iterator(this) ++ argsIter.flatMap(_.deepIter)
  final def deep: Vector[Expr] = deepIter.toVector
  def srcLoc: SrcLoc


  final def toStringPerLine: Vector[String] =
    (this match
      case Or(xs) => xs
      case _ => Vector(this)
    ).map(_.toString)

  def copyWithArgs(args: Vector[Expr]): Expr


object BaseExpr:
  abstract class Nullary extends Expr:
    final override def argsIter = Iterator.empty
    final override def precedence = Precedences.Nullary.ordinal
    final override def copyWithArgs(args: Vector[Expr]): Expr = { val Vector() = args; this }

  abstract class Unary extends Expr:
    val arg: Expr
    final override def argsIter = Iterator(arg)
    final def unap = Some(arg)
    final def barg = bra(arg)
    def doCopyWithArg(x: Expr): Unary
    final def copyWithArg(x: Expr): Unary = if x == arg then this else doCopyWithArg(x)
    final override def copyWithArgs(args: Vector[Expr]): Expr = { val Vector(x) = args; copyWithArg(x) }

  abstract class Binary extends Expr:
    val lhs: Expr
    val rhs: Expr
    def op: String
    final override def argsIter = Iterator(lhs, rhs)
    final def unap = Some((lhs, rhs))
    override def toString: String = s"${bra(lhs)} $op ${bra(rhs)}"
    def doCopyWithArg(x: Expr, y: Expr): Binary
    final def copyWithArg(x: Expr, y: Expr): Binary = if (x == lhs) && (y == rhs) then this else doCopyWithArg(x, y)
    final override def copyWithArgs(args: Vector[Expr]): Expr = { val Vector(x, y) = args; doCopyWithArg(x, y) }

  abstract class Variadic extends Expr:
    final override def argsIter = args.iterator
    final def unap = Some(args)
    final def bargs(sep: String) = args.map(bra).mkString(sep)
    def doCopyWithArgs(xs: Vector[Expr]): Variadic
    final override def copyWithArgs(xs: Vector[Expr]): Expr = if xs == args then this else doCopyWithArgs(xs)

  trait NonLexicalExpr extends Expr
  trait NonSyntacticalExpr extends Expr
  trait DesugarableExpr extends NonLexicalExpr with NonSyntacticalExpr
