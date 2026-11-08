package prosiak.generator.backend.common.language.printer
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.language.Language._


trait Printer extends PrinterPluralOps with PrinterDispatchOps:
  //---------- Toplevel ----------

  def doClassBody(x: ClassBody): Patch
  def doSwitchBody(x: SwitchBody): Patch
  def doEncodedNumericTable(x: EncodedNumericTable): Patch
  def doEncodedTokenNameTable(x: EncodedTokenNameTable): Patch

  //---------- Branch ----------

  def doBranchVoid(x: BranchVoid): Patch
  def doBranchReturn(x: BranchReturn): Patch

  //---------- Defn ----------

  def doMemberVarDefn(x: MemberVarDefn): Patch
  def doType(typ: Type): Patch

  //---------- Stmt ----------

  final def doNativeBlock(x: NativeBlock): Patch = doFrags(x.frags, isBlock = true)
  def doAssignMemberVar(x: AssignMemberVar): Patch
  def doClearMemberVar(x: ClearMemberVar): Patch
  def doMemberProcCall(x: MemberProcCall): Patch
  def doMemberProcCallWithTypeArg(x: MemberProcCallWithTypeArg): Patch

  //---------- Expr ----------

  final def doNativeExpr(x: NativeExpr): Patch = doFrags(x.frags, isBlock = false)
  def doMemberVarRef(x: MemberVarRef): Patch
  def doMemberFuncCall(x: MemberFuncCall): Patch
  def doStringLit(x: StringLit): Patch
  def doNullSemVal(x: NullSemVal): Patch
  def doCast(x: Cast): Patch
  def doVoidCtor(x: VoidCtor): Patch
  def doNoneCtor(x: NoneCtor): Patch
  def doSomeCtor(x: SomeCtor): Patch
  def doTupleCtor(x: TupleCtor): Patch
  def doEmptyListCtor(x: EmptyListCtor): Patch
  def doSingletonListCtor(x: SingletonListCtor): Patch
  def doListAppend(x: ListAppend): Patch

  //---------- Frag ----------

  private final def doFrags(xs: Vector[Frag], isBlock: Boolean): Patch =
    val parts = xs.map:
      case RawText(text) => text
      case EmbedExpr(expr) => doExpr(expr)
    Patch.raw(parts, isBlock)
