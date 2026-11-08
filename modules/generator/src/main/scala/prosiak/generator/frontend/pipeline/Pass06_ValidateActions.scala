package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, Stage, StageKind}
import prosiak.generator.frontend.ast.expr.Arrow
import prosiak.generator.frontend.ast.action.{Action, ActionFrag, Mutator}


object Pass06_ValidateActions:
  def run(root: Root): Unit !! LogFx =
    doLexical(root.lexicalStage) &!
    doSyntactical(root.syntacticalStage)


  def doLexical(stage: Stage): Unit !! LogFx =
    `do`:
      for rule <- stage.rules do
        val name = rule.name
        for expr <- rule.deepExpr do
          expr match
            case x @ Arrow(_, act) =>
              if act.getTransformers.size > 1 then
                Error.AtMostOne.Transformer(x.srcLoc).log.!

              if act.getJumps.size > 1 then
                Error.AtMostOne.Jump(x.srcLoc).log.!

              if act.getMutators.count(_.isInstanceOf[Mutator.Perform]) > 1 then
                Error.AtMostOne.Mutator(x.srcLoc).log.!
            case _ => ()


  def doSyntactical(stage: Stage): Unit !! LogFx =
    `do`:
      for rule <- stage.rules do
        val name = rule.name
        for expr <- rule.deepExpr do
          expr match
            case x @ Arrow(_, act) =>
              if act.frags.size > 1 then
                Error.IllegalInStage.MultiPartAction(name, x.srcLoc).log.!

              if act.lookaheadSize > 0 then
                Error.IllegalInStage.Lookahead(name, x.srcLoc).log.!

              for frag <- act.frags do
                frag match
                  case ActionFrag.JustEmitter(_) => Error.IllegalInStage.Emitter(name, x.srcLoc).log.!
                  case ActionFrag.JustJump(_) => Error.IllegalInStage.Jump(name, x.srcLoc).log.!
                  case ActionFrag.JustMutator(_) => Error.IllegalInStage.Mutator(name, x.srcLoc).log.!
                  case _ => ()
            case _ => ()
