package prosiak.generator.backend.common.language.printers
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.patch.Syntax._
import prosiak.generator.backend.common.language.Language._


object ScalaPrinter extends JavaishPrinter:
  //---------- Branch ----------

  override def doBranchVoid(x: BranchVoid) = block"""
    case ${x.value} => {
      ${x.stmts.stacked}
    }"""

  override def doBranchReturn(x: BranchReturn) = block"""
    case ${x.value} => {
      ${x.stmts.stacked}
      return ${x.result}
    }"""

  //---------- Defn ----------

  override def doMemberVarDefn(x: MemberVarDefn) =
    val t = doType(x.typ)
    val v = doInitialValue(x.typ)
    block"var ${x.name}: ${t} = ${v};"

  private def doInitialValue(typ: Type): Patch =
    typ match
      case Type.Foreign(s)  => inlin"null.asInstanceOf[$s]"
      case Type.Void        => "()" 
      case Type.Top         => "null"
      case Type.Bottom      => "null"
      case Type.String      => "\"\""
      case Type.Char        => "'\\u0000'"
      case Type.Int         => "0"
      case Type.Long        => "0L"
      case Type.Option(_)   => "null"
      case Type.List(_)     => "Vector()"
      case Type.Tuple(_)    => "null"

  override def doType(typ: Type) =
    typ match
      case Type.Foreign(s)  => inlin"$s"
      case Type.Void        => "Unit" 
      case Type.Top         => "Any"
      case Type.Bottom      => "Any"
      case Type.String      => "String"
      case Type.Char        => "Char"
      case Type.Int         => "Int"
      case Type.Long        => "Long"
      case Type.Option(t)   => inlin"Option[$t]"
      case Type.List(t)     => inlin"Vector[$t]"
      case Type.Tuple(ts)   => inlin"(${ts.map(doType).concatWithSep})"

  //---------- Stmt ----------

  override def doClearMemberVar(x: ClearMemberVar) = block"${x.name} = null.asInstanceOf[${x.typ}];"

  override def doMemberProcCallWithTypeArg(x: MemberProcCallWithTypeArg) =
    block"${x.name}[${doType(x.typ)}](${x.args.concatSep});"

  override def doCast(x: Cast) = inlin"${x.arg}.asInstanceOf[${x.typ}]"
  override def doVoidCtor(x: VoidCtor) = "()"
  override def doNoneCtor(x: NoneCtor) = "None"
  override def doSomeCtor(x: SomeCtor) = inlin"Some(${x.arg})"
  override def doTupleCtor(x: TupleCtor) = inlin"(${x.args.concatSep})"
  override def doEmptyListCtor(x: EmptyListCtor) = "Vector()"
  override def doSingletonListCtor(x: SingletonListCtor) = inlin"Vector(${x.arg})"
  override def doListAppend(x: ListAppend) = inlin"${x.list} :+ ${x.elem}"
  override def doNullSemVal(x: NullSemVal) = "()"
