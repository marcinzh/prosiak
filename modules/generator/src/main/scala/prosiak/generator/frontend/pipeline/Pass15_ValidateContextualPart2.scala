package prosiak.generator.frontend.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{ReaderEffect, MemoizerEffect}
import prosiak.generator.SrcLoc
import prosiak.generator.common.infra.{LogFx, Error}
import prosiak.generator.frontend.ast.defn.{Root, RuleDefn}
import prosiak.generator.frontend.ast.expr.{Expr, SymRef, Or, Sep, JuxArrow, CaptureSlice, Decapture}


object Pass15_ValidateContextualPart2:
  def run(root: Root): Unit !! LogFx =
    `do`:
      val acceptRules =
        root.lexicalStage.rules.filter: rule =>
          rule.deepExprIter.exists:
            case JuxArrow(_, action) => action.hasAccepts
            case _ => false
        .toSet
      `do`:
        for rule <- root.lexicalStage.targets do
          Memo.memo(rule).!
      .handleWith(Memo.handler(rule => visitOuter(rule.rhs)))
      .handleWith(Accept.handler(acceptRules))
      .!
    .handleWith(Dictionary.handler(root.lexicalStage.rulesByName))


  private case object Dictionary extends ReaderEffect[Map[String, RuleDefn]]
  private case object Accept extends ReaderEffect[Set[RuleDefn]]
  private case object Memo extends MemoizerEffect[RuleDefn, Unit]
  private type Dictionary = Dictionary.type
  private type Accept = Accept.type
  private type Memo = Memo.type
  private type Fx = Accept & Memo & Dictionary & LogFx

  private def visitOuter(expr: Expr): Unit !! Fx =
    `do`:
      expr match
        case SymRef(name) => Memo.memo(Dictionary.ask.!.apply(name)).!
        case Or(args) => args.foreachParEff(visitOuter).!
        case JuxArrow(args, action) =>
          // @#@TODO disallow Transform
          args.foreachParEff(visitInner).!
        case _ => visitInner(expr).!

  private def visitInner(expr: Expr): Unit !! Fx =
    def recur = expr.args.foreachEff(visitInner)
    `do`:
      expr match
        case JuxArrow(_, action) =>
          if action.hasAccepts then
            Error.NestedAccept(expr.srcLoc).log.!
          recur.!
        case SymRef(name) =>
          val rule = Dictionary.ask.!.apply(name)
          if Accept.ask.!.contains(rule) then
            Error.NestedAcceptByRef(name, expr.srcLoc).log.!
        case CaptureSlice(_) | Decapture(_) => ()
        case _ => recur.!
