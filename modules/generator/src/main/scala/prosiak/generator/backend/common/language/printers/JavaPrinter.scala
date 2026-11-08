package prosiak.generator.backend.common.language.printers
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.patch.Syntax._
import prosiak.generator.backend.common.language.Language._


object JavaPrinter extends JavaishPrinter:
  //---------- Branch ----------

  override def doBranchVoid(x: BranchVoid) = block"""
    case ${x.value} : {
      ${x.stmts.stacked}
    }"""

  override def doBranchReturn(x: BranchReturn) = block"""
    case ${x.value} : {
      ${x.stmts.stacked}
      return ${x.result}
    }"""

  //---------- Defn ----------

  override def doMemberVarDefn(x: MemberVarDefn) =
    val t = doType(x.typ)
    x.typ match
      case Type.List(t) =>
        val arr = inlin"ArrayList<${doType(t)}>"
        block"${arr} ${x.name} = new arr();"
      case t => block"${doType(t)} ${x.name};"

  override def doType(typ: Type): Patch =
    typ match
      case Type.Void | Type.Top | Type.Bottom => "Object"
      case Type.Foreign(x) => x
      case Type.String      => "String"
      case Type.Char        => "char"
      case Type.Int         => "int"
      case Type.Long        => "long"
      case Type.Option(t)   => doType(t)
      case Type.List(t)     => inlin"$t[]"   
      case Type.Tuple(ts)   => inlin"Tuple${ts.size}<${ts.concatSep}>" //@#@TODO https://github.com/arxila/javatuples

  //---------- Stmt ----------

  def doClearMemberVar(x: ClearMemberVar) =
    def null1 = block"${x.name} = null;"
    def ignore = Patch.emptyBlock
    x.typ match
      case Type.Void | Type.Top | Type.Bottom => null1
      case Type.Option(_) | Type.Tuple(_) | Type.String => null1
      case Type.List(_) => block"${x.name}.clear();"
      case Type.Char | Type.Int | Type.Long => ignore
      case Type.Foreign(x) => x match
        case "long" | "int" | "short" | "byte" | "char" | "boolean" => ignore
        case _ => null1

  override def doMemberProcCallWithTypeArg(x: MemberProcCallWithTypeArg) =
    block"${x.name}<${doType(x.typ)}>(${x.args.concatSep});"

  //---------- Expr ----------

  override def doCast(x: Cast) = inlin"(${x.typ}${x.arg}"
  override def doVoidCtor(x: VoidCtor) = inlin"null"
  override def doNoneCtor(x: NoneCtor) = inlin"none"
  override def doSomeCtor(x: SomeCtor) = inlin"Some(${x.arg})"
  override def doTupleCtor(x: TupleCtor) = inlin"(${x.args.concatSep})"
  override def doEmptyListCtor(x: EmptyListCtor) = ??? //@#@TODO typ: inlin"ArrayList<${doType(x.typ)}>"
  override def doSingletonListCtor(x: SingletonListCtor) = inlin"proSingletonListCtor(${x.arg})"
  override def doListAppend(x: ListAppend) = inlin"(${x.list}).add(${x.elem})"
  override def doNullSemVal(x: NullSemVal) = "null"
