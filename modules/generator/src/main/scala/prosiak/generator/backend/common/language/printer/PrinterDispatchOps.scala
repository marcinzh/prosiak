package prosiak.generator.backend.common.language.printer
import scala.language.implicitConversions
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.language.Language._


trait PrinterDispatchOps:
  self: Printer =>

  final def apply(stuff: Toplevel): Patch = stuff match
    case x: ClassBody => doClassBody(x)
    case x: SwitchBody => doSwitchBody(x)
    case x: EncodedNumericTable => doEncodedNumericTable(x)
    case x: EncodedTokenNameTable => doEncodedTokenNameTable(x)

  implicit final def doBranch(stuff: Branch): Patch = stuff match
    case x: BranchVoid => doBranchVoid(x)
    case x: BranchReturn => doBranchReturn(x)

  implicit final def doDefn(stuff: Defn): Patch = stuff match
    case x: MemberVarDefn => doMemberVarDefn(x)

  implicit final def doStmt(stuff: Stmt): Patch = stuff match
    case x: NativeBlock => doNativeBlock(x)
    case x: AssignMemberVar => doAssignMemberVar(x)
    case x: ClearMemberVar => doClearMemberVar(x)
    case x: MemberProcCall => doMemberProcCall(x)
    case x: MemberProcCallWithTypeArg => doMemberProcCallWithTypeArg(x)

  implicit final def doExpr(stuff: Expr): Patch = stuff match
    case x: NativeExpr => doNativeExpr(x)
    case x: MemberVarRef => doMemberVarRef(x)
    case x: MemberFuncCall => doMemberFuncCall(x)
    case x: StringLit => doStringLit(x)
    case x: NullSemVal => doNullSemVal(x)
    case x: Cast => doCast(x)
    case x: VoidCtor => doVoidCtor(x)
    case x: NoneCtor => doNoneCtor(x)
    case x: SomeCtor => doSomeCtor(x)
    case x: TupleCtor => doTupleCtor(x)
    case x: EmptyListCtor => doEmptyListCtor(x)
    case x: SingletonListCtor => doSingletonListCtor(x)
    case x: ListAppend => doListAppend(x)

  implicit final def doTyp_implicit(typ: Type): Patch = doType(typ)
