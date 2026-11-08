package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root}
import prosiak.generator.frontend.ast.expr.{Expr, Rep, Sep}


object Pass10_ValidateContextual:
  def run(root: Root): Unit !! LogFx =
    root.stages.foreachParEff: stage =>
      `do`:
        for rule <- stage.rules do
          visitExpr(rule.rhs).!

  private def visitExpr(expr: Expr): Unit !! LogFx =
    def recur1(x: Expr) = x.args.foreachEff(visitExpr)
    def recur = recur1(expr)
    `do`:
      expr match
        case Rep(Sep(a, b)) => recur1(a).!; recur1(b).!
        case Sep(_, _) => Error.IllegalInContext.Separator(expr.srcLoc).log.!; recur.!
        case _ => recur.!
