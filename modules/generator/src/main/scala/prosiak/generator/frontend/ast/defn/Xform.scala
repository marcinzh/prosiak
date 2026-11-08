package prosiak.generator.frontend.ast.defn
import turbolift.!!
import turbolift.Extensions._ 
import turbolift.bindless._ 
import prosiak.generator.frontend.ast.defn.{Root, Stage, RuleDefn}
import prosiak.generator.frontend.ast.expr.Expr


object Xform:
  extension (thiz: Root)
    def mapStages(f: Stage => Stage): Root =
      thiz.copy(
        lexicalStage = f(thiz.lexicalStage),
        syntacticalStage = f(thiz.syntacticalStage),
      )

    def mapStagesEff[U](f: Stage => Stage !! U): Root !! U =
      `do`:
        val (a, b) = (f(thiz.lexicalStage) *! f(thiz.syntacticalStage)).!
        thiz.copy(
          lexicalStage = a,
          syntacticalStage = b,
        )


  extension (thiz: Stage)
    def mapRules(f: RuleDefn => RuleDefn): Stage =
      thiz.copy(rules = thiz.rules.map(f))

    def mapRulesParEff[U](f: RuleDefn => RuleDefn !! U): Stage !! U =
      `do`:
        thiz.copy(rules = thiz.rules.mapParEff(f).!)

    def mapRulesEff[U](f: RuleDefn => RuleDefn !! U): Stage !! U =
      `do`:
        thiz.copy(rules = thiz.rules.mapEff(f).!)


  extension (thiz: RuleDefn)
    def mapExprEff[U](f: Expr => Expr !! U): RuleDefn !! U =
      `do`:
        thiz.copy(rhs = f(thiz.rhs).!)
