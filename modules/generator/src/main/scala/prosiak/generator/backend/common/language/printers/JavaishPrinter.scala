package prosiak.generator.backend.common.language.printers
import prosiak.generator.common.TextExtensions._
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Syntax._
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.language.Language._
import prosiak.generator.backend.common.language.printer.Printer


trait JavaishPrinter extends Printer:
  //---------- Toplevel ----------
  override def doClassBody(x: ClassBody) = x.defns.stacked
  override def doSwitchBody(x: SwitchBody) = x.branches.stacked

  override def doEncodedNumericTable(x: EncodedNumericTable) = 
    inlin"""prosiak.runtime.Util.decode${x.wordName}s(
      ${breakLongTextIntoSumOfLines(x.encodedText)}
    )"""

  override def doEncodedTokenNameTable(x: EncodedTokenNameTable) = 
    //@#@TODO can't naively break lines because of escapes
    inlin"""prosiak.runtime.Util.decodeTokenNames(
      ${x.encodedText}
    )"""

  protected def breakLongTextIntoSumOfLines(text: String) =
    val rows = if text.isEmpty then Vector("") else text.grouped(80).toVector
    val as = rows.dropRight(1).map(row => "\"" ++ row ++ "\" +")
    val bs = rows.takeRight(1).map(row => "\"" ++ row ++ "\"")
    Patch.lines(as ++ bs)

  //---------- Stmt ----------

  override def doAssignMemberVar(x: AssignMemberVar) = block"${x.name} = ${x.expr};"
  override def doMemberProcCall(x: MemberProcCall) = block"${x.name}(${x.args.concatSep});"

  //---------- Expr ----------

  override def doMemberVarRef(x: MemberVarRef) = x.name
  override def doMemberFuncCall(x: MemberFuncCall) = inlin"${x.name}(${x.args.concatSep})"
  override def doStringLit(x: StringLit) = x.value.quote
