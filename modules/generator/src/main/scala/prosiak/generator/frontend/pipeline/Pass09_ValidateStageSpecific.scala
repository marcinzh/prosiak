package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, Stage, StageKind, RuleDefn}
import prosiak.generator.frontend.ast.action.CodeFrag
import prosiak.generator.frontend.ast.expr._


object Pass09_ValidateStageSpecific:
  def run(root: Root): Unit !! LogFx =
    root.stages.foreachParEff: stage =>
      stage.rules.foreachParEff: rule =>
        checkRule(rule, stage) &!
        rule.deepExpr.foreachParEff: expr =>
          stage.kind match
            case StageKind.Lexical => checkLexicalExpr(rule, expr) 
            case StageKind.Syntactical => checkSyntacticalExpr(rule, expr)

  private def checkRule(rule: RuleDefn, stage: Stage): Unit !! LogFx =
    `do`:
      if stage.kind.isSyntactical && rule.isHashtag then
        Error.IllegalInStage.HashtagRule(rule.name, rule.srcLoc).log.!

  private def checkLexicalExpr(rule: RuleDefn, x: Expr): Unit !! LogFx =
    x match
      case JuxArrow(_, act) => act.getCodes.flatMap(_.frags).forsomeEff:
        case CodeFrag.ArgStart(_) => Error.IllegalInStage.IndexedStart(rule.name, x.srcLoc).log
        case CodeFrag.ArgEnd(_) => Error.IllegalInStage.IndexedEnd(rule.name, x.srcLoc).log
      case _ => !!.unit


  private def checkSyntacticalExpr(rule: RuleDefn, x: Expr): Unit !! LogFx =
    x match
      case CharSet(_)      => Error.IllegalInStage.CharSet(rule.name, x.srcLoc).log
      case Eof()           => Error.IllegalInStage.Eof(rule.name, x.srcLoc).log
      case Wildcard()      => Error.IllegalInStage.Wildcard(rule.name, x.srcLoc).log
      case Keywords()      => Error.IllegalInStage.Keywords(rule.name, x.srcLoc).log
      case Lookahead(_, _) => Error.IllegalInStage.Lookahead(rule.name, x.srcLoc).log
      case CaptureSlice(_) => Error.IllegalInStage.CaptureSlice(rule.name, x.srcLoc).log
      case _ => !!.unit
