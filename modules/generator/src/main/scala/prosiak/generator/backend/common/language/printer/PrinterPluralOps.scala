package prosiak.generator.backend.common.language.printer
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.language.Language._


trait PrinterPluralOps:
  self: Printer =>

  extension (thiz: Vector[Defn])
    @annotation.targetName("stacked_Defn")
    def stacked = thiz.map(doDefn).concatNoSep

  extension (thiz: Vector[Stmt])
    @annotation.targetName("stacked_Stmt")
    def stacked = thiz.map(doStmt).concatNoSep

  extension (thiz: Vector[Branch])
    @annotation.targetName("stacked_Branch")
    def stacked = thiz.map(doBranch).concatNoSep

  extension (thiz: Vector[Expr])
    @annotation.targetName("concatNoSep_Expr")
    def concatNoSep = thiz.map(doExpr).concatNoSep
    @annotation.targetName("concatSep_Expr")
    def concatSep = thiz.map(doExpr).concatWithSep

  extension (thiz: Vector[Type])
    @annotation.targetName("concatSep_Type")
    def concatSep = thiz.map(doType).concatWithSep
