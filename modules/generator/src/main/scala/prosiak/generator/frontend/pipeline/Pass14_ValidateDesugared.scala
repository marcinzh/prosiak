package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.common.infra.{LogFx, Invalid}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.frontend.ast.expr.BaseExpr.{NonLexicalExpr, NonSyntacticalExpr}


object Pass14_ValidateDesugared:
  def run(root: Root): Unit !! LogFx =
    root.stages.foreachParEff: stage =>
      `do`:
        val isLex = stage.kind.isLexical
        for rule <- stage.rules do
          for expr <- rule.deepExpr do
            expr match
              case x: NonLexicalExpr if isLex => Invalid()
              case x: NonSyntacticalExpr if !isLex => Invalid()
              case _ => ()
