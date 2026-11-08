package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.common.infra.{LogFx, Warning}
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.frontend.ast.expr.SymRef


object Pass05_DetectInconsistent:
  def run(root: Root): Unit !! LogFx =
    `do`:
      val stage = root.lexicalStage
      for rule <- stage.rules do
        for expr <- rule.deepExpr do
          expr match
            case symref @ SymRef(name) =>
              stage.rulesByName.get(name) match
                case Some(rule2) =>
                  if symref.isHashtag && !rule2.isHashtag then
                    Warning.HashtagMismatch(name, true, symref.srcLoc).log.!
                  if !symref.isHashtag && rule2.isHashtag then
                    Warning.HashtagMismatch(name, false, symref.srcLoc).log.!
                case None => ()
            case _ => ()
