package prosiak.generator.backend.common.language
import prosiak.generator.frontend.typ.Type


object Language:
  sealed trait Toplevel
  final case class ClassBody(defns: Vector[Defn]) extends Toplevel
  final case class SwitchBody(branches: Vector[Branch]) extends Toplevel
  final case class EncodedNumericTable(wordName: String, encodedText: String) extends Toplevel
  final case class EncodedTokenNameTable(encodedText: String) extends Toplevel

  sealed trait Branch
  final case class BranchVoid(value: Int, stmts: Vector[Stmt]) extends Branch
  final case class BranchReturn(value: Int, stmts: Vector[Stmt], result: Expr) extends Branch

  sealed trait Defn
  final case class MemberVarDefn(name: String, typ: Type) extends Defn

  sealed trait Stmt
  final case class NativeBlock(frags: Vector[Frag]) extends Stmt
  final case class AssignMemberVar(name: String, expr: Expr) extends Stmt
  final case class ClearMemberVar(name: String, typ: Type) extends Stmt
  final case class MemberProcCall(name: String, args: Vector[Expr]) extends Stmt
  final case class MemberProcCallWithTypeArg(name: String, typ: Type, args: Vector[Expr]) extends Stmt

  sealed trait Expr
  final case class NativeExpr(frags: Vector[Frag]) extends Expr
  final case class MemberVarRef(name: String) extends Expr
  final case class MemberFuncCall(name: String, args: Vector[Expr]) extends Expr
  final case class StringLit(value: String) extends Expr
  final case class NullSemVal() extends Expr

  final case class Cast(arg: Expr, typ: Type) extends Expr
  final case class VoidCtor() extends Expr
  final case class NoneCtor() extends Expr
  final case class SomeCtor(arg: Expr) extends Expr
  final case class TupleCtor(args: Vector[Expr]) extends Expr
  final case class EmptyListCtor() extends Expr
  final case class SingletonListCtor(arg: Expr) extends Expr
  final case class ListAppend(list: Expr, elem: Expr) extends Expr

  sealed trait Frag
  final case class RawText(text: String) extends Frag
  final case class EmbedExpr(expr: Expr) extends Frag

  object MemberProcCall:
    def apply(name: String, args: Expr*): MemberProcCall = MemberProcCall(name, args.toVector)

  object MemberProcCallWithTypeArg:
    def apply(name: String, typ: Type, args: Expr*): MemberProcCallWithTypeArg = MemberProcCallWithTypeArg(name, typ, args.toVector)

  object MemberFuncCall:
    def apply(name: String, args: Expr*): MemberFuncCall = MemberFuncCall(name, args.toVector)

  object NativeExpr:
    def apply(frags: Frag*): NativeExpr = NativeExpr(frags.toVector)
    def apply(text: String): NativeExpr = NativeExpr(Vector(RawText(text)))

  object NativeBlock:
    def apply(frags: Frag*): NativeBlock = NativeBlock(frags.toVector)

  def intLiteral(n: Int): Expr = NativeExpr(n.toString)