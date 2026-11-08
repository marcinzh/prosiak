package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{ReaderEffect, WriterEffectK}
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.frontend.ast.expr._
import prosiak.generator.frontend.ast.action.{Action, ActionFrag, Transformer, Mutator, Code}
import prosiak.generator.frontend.typ.Type
import prosiak.generator.middle.larry.grammar.{CFG, Rule, Symb, Terminal, NonTerminal, NonTerminalFactory}
import prosiak.generator.middle.larry.vmachine.{Instruction, Selector}
import prosiak.generator.common.infra.{LogFx, ConfigFx}


object Pass1_Interpret:
  def run(root: Root): CFG !! (LogFx & ConfigFx) =
    val allTerminals = Terminal.makeAll(root.keywords, root.tokens.map(_.name)) 
    val originalNonTerminals = NonTerminal.makeAllOriginals(root.syntacticalStage.rules.map(_.name))

    val dictionary = Dictionary(
      keywords = allTerminals.collect { case t @ Terminal.Keyword(s) => s -> t }.toMapSafe,
      hashtags = allTerminals.collect { case t @ Terminal.Hashtag(s) => s -> t }.toMapSafe,
      rules = originalNonTerminals.collect { case nt @ NonTerminal.Original(s) => s -> nt }.toMapSafe,
    )

    val targetNonTerminals = root.syntacticalStage.targets.map(target => dictionary.rules(target.name))

    `do`:
      val (allRules, allNonTerminals) =
        `do`:
          for rule <- root.syntacticalStage.rules do
            val capturing = rule.typ != Type.Void
            val lhs = dictionary.rules(rule.name)
            withLhs(lhs):
              visitExpr(rule.rhs)
            .handleWith(EnvCapturing.handler(capturing))
            .!
        .handleWith(RuleSink.handler.justState)
        .handleWith(NonTerminalFactory.handler(originalNonTerminals))
        .handleWith(EnvDictionary.handler(dictionary))
        .!

      val cfg = new CFG(
        rules = allRules,
        terminals = allTerminals,
        nonTerminals = allNonTerminals,
        targets = targetNonTerminals,
      )

      if ConfigFx.ask.!.doAugmentCfg then
        cfg.augmented()
      else
        cfg


  private case object EnvDictionary extends ReaderEffect[Dictionary]
  private case object EnvCapturing extends ReaderEffect[Boolean]
  private case object RuleSink extends WriterEffectK[Vector, Rule]
  private type EnvDictionary = EnvDictionary.type
  private type EnvCapturing = EnvCapturing.type
  private type RuleSink = RuleSink.type
  
  private type Fx = LogFx
    & EnvDictionary
    & RuleSink
    & EnvCapturing
    & NonTerminalFactory

  private final case class Dictionary(
    val keywords: Map[String, Terminal],
    val hashtags: Map[String, Terminal],
    val rules: Map[String, NonTerminal]
  )

  private def getCurrentLhs = NonTerminalFactory.clonee

  private def withLhs[A, U](nont: NonTerminal)(body: A !! U): A !! (NonTerminalFactory & U) =
    NonTerminalFactory.withClonee(nont)(body)
  
  private def withFreshLhs[A, U](body: NonTerminal => A !! U): A !! (NonTerminalFactory & U) =
    `do`:
      val nont = NonTerminalFactory.fresh.!
      withLhs(nont)(body(nont)).!

  private def locallySkip[A, U](body: A !! U): A !! (EnvCapturing & U) =
    EnvCapturing.localPut(false)(body)

  private def cap(ins: => Instruction): Instruction !! EnvCapturing =
    EnvCapturing.asks(if _ then ins else Instruction.PushVoid)

  private def emitRule(lhs: NonTerminal, rhs: Vector[Symb], ins: Instruction): Unit !! RuleSink =
    RuleSink.tell(new Rule(lhs, rhs, ins))

  private def emitRuleCap(lhs: NonTerminal, rhs: Vector[Symb], ins: => Instruction): Unit !! (RuleSink & EnvCapturing) =
    `do`:
      val ins2 = cap(ins).!
      emitRule(lhs, rhs, ins2).!

  //// ---------- visit Expr ---------- 

  private def visitExpr(expr: Expr): Unit !! Fx =
    expr match
      case Or(xs) => xs.foreachEff(visitExpr)
      case Opt(x) =>
        `do`:
          val oldLhs = getCurrentLhs.!
          withFreshLhs: newLhs =>
            `do`:
              emitRuleCap(oldLhs, Vector(newLhs), Instruction.ReduceSome).!
              emitRuleCap(oldLhs, Vector(), Instruction.PushNone).!
              visitExpr(x).!
          .!
      case x: RepSep => visitRep(x)
      case JuxArrow(xs, a) => visitArrow(xs, a)
      case SymRef(_) => visitArrow(Vector(expr), Action(Transformer.Select(0)))
      case StrLit(_) | Decapture(_) => visitArrow(Vector(expr), Action(Transformer.Discard))
      case _ => sys.error("impossible")


  private def factorOut(expr: Expr): Symb !! Fx =
    expr match
      case StrLit(x) => EnvDictionary.asks(_.keywords(x))
      case SymRef.Hashtag(x) => EnvDictionary.asks(_.hashtags(x))
      case SymRef.Plain(x) => EnvDictionary.asks(_.rules(x))
      case Decapture(x) => locallySkip(factorOut(x))
      case _ => withFreshLhs(newLhs => visitExpr(expr).as(newLhs))

  //// ---------- visit Arrow ---------- 

  private def visitArrow(args: Vector[Expr], action: Action): Unit !! Fx =
    `do`:
      val symbs = args.mapEff(factorOut).!
      val ins = makeArrowIns(args, action).!
      val lhs = getCurrentLhs.!
      emitRule(lhs, symbs, ins).!

  private def makeArrowIns(args: Vector[Expr], action: Action): Instruction !! Fx =
    object Overloaded:
      def sel(is: Vector[Int]): Selector = Selector(args.size, is, args.map(_.typ))
      def sel(c: Code): Selector = sel(c.usedArgs.toVector.sorted)
      def sel(mc: Option[Code]): Selector = mc.map(sel(_)).getOrElse(sel(Vector()))
    import Overloaded._
    action.frags match
      case Vector(p) => p match
        case ActionFrag.JustTransformer(Transformer.Select(i)) => cap(Instruction.SelectOne(sel(Vector(i))))
        case ActionFrag.JustTransformer(Transformer.Tuplify(is)) => cap(Instruction.ReduceTuple(sel(is)))
        case ActionFrag.JustTransformer(Transformer.Invoke(c)) => cap(Instruction.Invoke(sel(c), c))
        case ActionFrag.JustMutator(Mutator.RaiseError(mc)) => Instruction.Error(sel(mc), mc).pure_!!
        case ActionFrag.JustMutator(Mutator.Perform(c)) => sys.error("impossible")
        case _ => sys.error("impossible")
      case _ => sys.error("impossible")

  //// ---------- visit Rep ---------- 

  private def visitRep(repSep: RepSep): Unit !! Fx =
    `do`:
      val elem = factorOut(repSep.lhs).!
      val maySep = repSep.maySep.map(factorOut).traverse.!
      unroll(repSep.times, elem, maySep).!


  private def unroll(times: Times, elem: Symb, maySep: Option[Symb]): Unit !! Fx =
    def sepElem = maySep.toVector :+ elem
    def sepAppend = if maySep.isDefined then Instruction.AppendToListWithSep else Instruction.AppendToList 

    def zero(lhs: NonTerminal)            = emitRuleCap(lhs, Vector()        , Instruction.PushEmptyList)
    def pass(lhs: NonTerminal, rhs: Symb) = emitRuleCap(lhs, Vector(rhs)     , Instruction.Pass)
    def more(lhs: NonTerminal, rhs: Symb) = emitRuleCap(lhs, rhs +: sepElem  , sepAppend)
    def one(lhs: NonTerminal)             = emitRuleCap(lhs, Vector(elem)    , Instruction.ReduceSingletonList)
    def many(lhs: NonTerminal)            = more(lhs, lhs)

    def repsep0(lhs: NonTerminal): Unit !! Fx =
      `do`:
        val fr = NonTerminalFactory.fresh.!
        zero(lhs).!
        pass(lhs, fr).!
        one(fr).!
        more(fr, fr).!

    def chainExactly(times: Int, lhs: NonTerminal): Unit !! Fx =
      times match
        case 0 => sys.error("impossible")
        case 1 => one(lhs)
        case m =>
          `do`:
            val fr = NonTerminalFactory.fresh.!
            more(lhs, fr).!
            chainExactly(m - 1, fr).!

    def chainAtMost(times: Int, lhs: NonTerminal): NonTerminal !! Fx =
      `do`:
        times match
          case 0 => lhs
          case m =>
            val fr = NonTerminalFactory.fresh.!
            pass(lhs, fr).!
            more(lhs, fr).!
            chainAtMost(m - 1, fr).!

    `do`:
      val lhs = getCurrentLhs.!
      import Times._
      times match
        case AtLeast(0) if !maySep.isDefined => zero(lhs).!; many(lhs).!
        case AtLeast(0) => repsep0(lhs).!
        case AtLeast(n) => many(lhs).!; chainExactly(n, lhs).!
        case Exactly(0) => zero(lhs).!
        case Exactly(n) => chainExactly(n, lhs).!
        case Between(0, 1) => zero(lhs).!; one(lhs).!
        case Between(0, m) =>
          val last = chainAtMost(m - 1, lhs).!
          zero(last).!
          one(last).!
        case Between(n, m) =>
          val last = chainAtMost(m - n, lhs).!
          chainExactly(n, last).!

  /********
    A = NonTerminal being repeated 
    R = fresh NonTerminal for repetition
    T = fresh NonTerminal for temp 
    S = separator

    A*
      R = ε
      R = R A
    A+  
      R = A
      R = R A

    (A/S)*
      R = ε
      R = T
      T = A 
      T = T S A

    (A/S)+
      R = A
      R = R S A
  ********/
