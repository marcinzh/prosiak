package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.ReaderEffect
import prosiak.generator.common.infra.{LogFx, Error, Invalid}
import prosiak.generator.frontend.ast.defn.{Root, RuleDefn, TypeSpec}
import prosiak.generator.frontend.ast.defn.Xform._
import prosiak.generator.frontend.ast.expr.{Expr, Arrow, Or}
import prosiak.generator.frontend.ast.action.{Action, ActionFrag, Emitter, Transformer, Code, CodeFrag}
import prosiak.generator.frontend.typ.Type


object Pass11_DesugarImplicitEmitters:
  def run(root: Root): Root !! LogFx =
    `do`:
      root.copy(lexicalStage = root.lexicalStage.mapRulesParEff(visitRule).!)


  private case object CurrentRule extends ReaderEffect[RuleDefn]
  private type CurrentRule = CurrentRule.type
  private type Fx = LogFx & CurrentRule


  private def visitRule(rule: RuleDefn): RuleDefn !! LogFx = 
    `do`:
      if rule.isHashtag then
        val newRhs = visitExpr(rule.rhs).handleWith(CurrentRule.handler(rule)).!
        rule.copy(rhs = newRhs)
      else
        validateNoNameless(rule).!
        rule


  private def visitExpr(expr: Expr): Expr !! Fx =
    `do`:
      expr match
        case expr @ Arrow(x, a) => expr.copy(action = visitAction(a).!)
        case expr @ Or(xs) => xs.mapParEff(visitExpr).map(expr.copyWithArgs).!
        case _ =>
          val mc = if CurrentRule.ask.!.isCapturable then Some(Code.select(0)) else None
          val emitter = Emitter.Hashtag(CurrentRule.ask.!.name, mc)
          Arrow(expr, Action(emitter), expr.srcLoc)


  private def visitAction(action: Action): Action !! Fx =
    `do`:
      action.copy(frags = action.frags.mapParEff(visitFrag).!)


  private def visitFrag(frag: ActionFrag): ActionFrag !! Fx =
    `do`:
      frag match
        case ActionFrag.JustEmitter(Emitter.Nameless(mc)) =>
          ActionFrag(Emitter.Hashtag(CurrentRule.ask.!.name, mc))
        case ActionFrag.JustTransformer(tr) =>
          val mc = tr match
            case Transformer.Invoke(c) => Some(c)
            case Transformer.Select(i) => Some(Code.select(i))
            case Transformer.Discard => None
            case _ => Invalid()
          ActionFrag(Emitter.Hashtag(CurrentRule.ask.!.name, mc))
        case x => x


  private def validateNoNameless(rule: RuleDefn): Unit !! LogFx =
    rule.deepExprIter.forsomeEff:
      case Arrow(_, act) => act.frags.forsomeEff:
        case ActionFrag.JustEmitter(Emitter.Nameless(_)) =>
          Error.NamelessEmitWithoutHashtag(rule.name, rule.srcLoc).log
