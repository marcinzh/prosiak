package prosiak.generator.middle.felix.pipeline
import java.lang.Character
import scala.util.chaining._
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{ReaderEffect, AutoInc}
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.infra.Invalid
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.common.data.character.CodePoint.Syntax._
import prosiak.generator.frontend.ast.defn.{Root, RuleDefn}
import prosiak.generator.frontend.ast.expr._
import prosiak.generator.frontend.ast.action.{ActionFrag, Jump, Mutator, Emitter, Transformer, Code}
import prosiak.generator.frontend.typ.Type
import prosiak.generator.middle.felix.normalizer.Normalizer
import prosiak.generator.middle.felix.normalizer.NormalizerOps._
import prosiak.generator.middle.felix.vmachine.{Register, RegisterFactory, DataInstruction, MutInstruction}
import prosiak.generator.middle.felix.rx.{Rx, RxKit, Action}


object Pass1_Interpret:
  def run(root: Root): RxKit !! Normalizer =
    `do`:
      for (targetRule, targetIndex) <- root.lexicalStage.targets.zipWithIndex yield
        interpretEmittable(targetRule.rhs)
        .handleWith(CurrentTarget.handler(targetIndex))
        .!
    .handleWith(RegisterFactory.handler)
    .handleWith(AcceptSerno.handler.dropState)
    .handleWith(EnvCapturing.handler(CaptureMode.Emit))
    .handleWith(EnvDictionary.handler(makeDictionary(root)))
    .map { case (targets, registers) => RxKit(targets, registers) }


  private case object EnvDictionary extends ReaderEffect[Dictionary]
  private case object AcceptSerno extends AutoInc
  private case object CurrentTarget extends ReaderEffect[Int]
  private case object EnvCapturing extends ReaderEffect[CaptureMode]
  private type EnvDictionary = EnvDictionary.type
  private type AcceptSerno = AcceptSerno.type
  private type CurrentTarget = CurrentTarget.type
  private type EnvCapturing = EnvCapturing.type

  private type Fx =
    Normalizer & RegisterFactory & 
    EnvDictionary & AcceptSerno & CurrentTarget & EnvCapturing

  private final case class Dictionary(
    rulesByName: Map[String, RuleDefn],
    targetsByName: Map[String, Int],
  )

  private enum CaptureMode:
    case Emit
    case Discard
    case Transform(register: Register.General)
    case Slice(register: Register.SliceMarker)


  private def makeDictionary(root: Root): Dictionary =
    Dictionary(
      rulesByName = root.lexicalStage.rules.map(r => (r.name, r)).toMapSafe,
      targetsByName = root.lexicalStage.targets.map(_.name).zipWithIndex.toMapSafe,
    )


  private def interpretEmittable(expr: Expr): Rx !! Fx =
    `do`:
      expr match
        case SymRef(name) => interpretEmittable(EnvDictionary.ask.!.rulesByName(name).rhs).!

        case Or(args) => args.mapEff(interpretEmittable).!.foldOr.!

        case JuxArrow(_, _) => interpret(expr).!

        case _ =>
          //// default accept action
          val num = AcceptSerno.next.!
          val rx = interpretDecaptured(expr).!
          val jump = Action.Jump.Goto(CurrentTarget.ask.!)
          val action = Action(
            orderOfOccurence = num,
            unordered = Action.Accept(
              delayedInstructions = Vector(),
              mutInstructions = Vector(),
              backtrackRegOpt = None,
              jump = jump,
            )
          )
          (rx :-> action).!


  private def interpret(expr: Expr): Rx !! Fx =
    `do`:
      expr match
        case SymRef(name) => interpret(EnvDictionary.ask.!.rulesByName(name).rhs).!

        case strLit: StrLit =>
          EnvCapturing.ask.! match
            case CaptureMode.Transform(resultReg) =>
              val (sliceRx, sliceReg) = interpretSlice(expr).!
              (sliceRx :--> DataInstruction.CaptureSlice(resultReg, sliceReg)).!
            case _ =>
              val fuzzyChars =
                strLit.text.iterator.map: char =>
                  if strLit.caseSensitive then
                    FuzzyChar(char)
                  else
                    FuzzyChar(Character.toLowerCase(char)) | FuzzyChar(Character.toUpperCase(char))
              val rxs = fuzzyChars.mapEff(const).!
              rxs.foldJux.!

        case charSet: CharSet =>
          val ch1 =
            charSet.items.map:
              case CharSetItem.One(a) => FuzzyChar(a)
              case CharSetItem.Range(a, b) => FuzzyChar(a, b)
            .foldUnion
          val ch2 = if charSet.negated then FuzzyChar.FullWithoutEof ~ ch1 else ch1
          interpretChar(ch2).!

        case jar: JuxArrow => interpretJuxArrow(jar).!

        case Or(args) =>
          EnvCapturing.ask.! match
            case CaptureMode.Transform(resultReg) =>
              val branchRxs =
                for arg <- args yield
                  interpretArg(arg).! match
                    case (argRx, Some(argReg), insOpt) =>
                      val inss = insOpt.toVector :+ DataInstruction.Move(resultReg, argReg)
                      (argRx :--> inss).!
                    case (argRx, _, _) => argRx
              branchRxs.foldOr.!
            case _ => args.mapEff(interpret).!.foldOr.!

        case Opt(arg) =>
          EnvCapturing.ask.! match
            case CaptureMode.Transform(resultReg) =>
              val optionReg = RegisterFactory.freshOptionAccumulator(arg.typ).!
              val noneRx = (ε :--> DataInstruction.NoneCtor(optionReg)).!
              val someRx =
                val (argRx, argReg) = interpretCaptured(expr).!
                (argRx :--> DataInstruction.SomeCtor(optionReg, argReg)).!
              val optionRx = (noneRx ||| someRx).!
              (optionRx :--> DataInstruction.OptionDtor(resultReg, optionReg)).!
            case _ =>
              val rx = interpret(arg).!
              (ε ||| rx).!

        case expr @ RepSep(arg, sep) =>
          EnvCapturing.ask.! match
            case CaptureMode.Transform(resultReg) =>
              val listReg = RegisterFactory.freshListAccumulator(arg.typ).!
              val ctorRx = (ε :--> DataInstruction.EmptyListCtor(listReg)).!
              val dtorRx =
                val repRx = 
                  val accumRx =
                    val (argRx, argReg) = interpretCaptured(arg).!
                    (argRx :--> DataInstruction.AppendToList(listReg, argReg)).!
                  val sepRx = interpretDecaptured(sep).!
                  ((accumRx, sepRx) |^| expr.times).!
                (repRx :--> DataInstruction.ListDtor(resultReg, listReg)).!
              (ctorRx |*| dtorRx).!
            case _ =>
              val argRx = interpret(arg).!
              val sepRx = interpret(sep).!
              ((argRx, sepRx) |^| expr.times).!

        case CaptureSlice(arg) =>
          EnvCapturing.ask.! match
            case CaptureMode.Transform(resultReg) =>
              val (sliceRx, sliceReg) = interpretSlice(arg).!
              (sliceRx :--> DataInstruction.CaptureSlice(resultReg, sliceReg)).!
            case _ => interpret(arg).!

        case Not(arg) => (~interpret(arg).!).!

        case Decapture(expr) => interpretDecaptured(expr).!
        case Epsilon() => ε
        case Wildcard() => interpretChar(FuzzyChar.FullWithoutEof).!
        case Eof() => const(FuzzyChar.Eof).!
        case _ => sys.error("impossible")


  private def interpretSlice(expr: Expr): (Rx, Register.SliceMarker) !! Fx =
    `do`:
      val sliceReg = RegisterFactory.freshSliceMarker.!
      val startRx = (ε :--> DataInstruction.SliceStart(sliceReg)).!
      val contentRx = EnvCapturing.localPut(CaptureMode.Slice(sliceReg))(interpret(expr)).!
      val endRx = (ε :--> DataInstruction.SliceEnd(sliceReg)).!
      val sliceRx = ((startRx |*| contentRx).! |*| endRx).!
      (sliceRx, sliceReg)


  private def interpretChar(ch: FuzzyChar): Rx !! Fx =
    `do`:
      val rx = const(ch).!
      EnvCapturing.ask.! match
        case CaptureMode.Transform(resultReg) => (rx :--> DataInstruction.CaptureChar(resultReg)).!
        case _ => rx


  private def interpretDecaptured(expr: Expr): Rx !! Fx =
    EnvCapturing.localPut(CaptureMode.Discard)(interpret(expr))


  private def interpretCaptured(expr: Expr): (Rx, Register.General) !! Fx =
    `do`:
      val reg = RegisterFactory.freshGeneral(expr.typ).!
      val rx = EnvCapturing.localPut(CaptureMode.Transform(reg))(interpret(expr)).!
      (rx, reg)


  private def interpretJuxArrow(jar: JuxArrow): Rx !! Fx =
    `do`:
      val relativize: Code => Code =
        val m = jar.action.usedArgs.toVector.sorted.zipWithIndex.toMap
        c => c.modArgs(m)
      EnvCapturing.ask.! match
        case CaptureMode.Transform(resultReg) =>
          val (juxRx, argRegs, argInss) = interpretArgs(jar.args).!
          val transformerIns = jar.action.getTransformers.headOption match
            case None => Invalid(jar.srcLoc)
            case Some(Transformer.Discard) => DataInstruction.Void(resultReg)
            case Some(Transformer.Select(i)) => DataInstruction.Move(resultReg, argRegs.head)
            case Some(Transformer.Tuplify(_)) => DataInstruction.TupleCtor(resultReg, argRegs)
            case Some(Transformer.Invoke(c)) => DataInstruction.CallFunction(resultReg, argRegs, relativize(c))
          (juxRx :--> (argInss :+ transformerIns)).!

        case CaptureMode.Emit =>
          val ((juxRx, argRegs, argInss), backtrackRegOpt) =
            val n = jar.action.lookaheadSize
            if n == 0 then
              (interpretArgs(jar.args).!, None)
            else
              val (rx1, argRegs1, argInss1) = interpretArgs(jar.args.dropRight(n)).!
              val backtrackReg = RegisterFactory.freshLookaheadMarker.!
              val markRx = (ε :--> DataInstruction.MarkLookahead(backtrackReg)).!
              val (rx2, argRegs2, argInss2) = interpretArgs(jar.args.takeRight(n)).!
              val fullRx = ((rx1 |*| markRx).! |*| rx2).!
              ((fullRx, argRegs1 ++ argRegs2, argInss1 ++ argInss2), Some(backtrackReg))

          val mutInss1 =
            jar.action.getMutators.map:
              case Mutator.Ignore => MutInstruction.Nop
              case Mutator.Perform(c) => MutInstruction.CallProcedure(argRegs, relativize(c))
              case Mutator.RaiseError(mc) => MutInstruction.RaiseError(argRegs, mc.map(relativize))
              case Mutator.Expected(ch) => MutInstruction.Expected(ch)

          val mutInss2 =
            jar.action.getEmitters.map:
              case Emitter.Keyword(s) => MutInstruction.EmitKeyword(s)
              case Emitter.Hashtag(s, mc) => MutInstruction.EmitHashtag(s, argRegs, mc.map(relativize))
              case Emitter.Nameless(_) => sys.error("impossible")

          val action =
            val num = AcceptSerno.next.!
            val jump = jar.action.getJumps.headOption match
              case None => Action.Jump.Goto(CurrentTarget.ask.!)
              case Some(jump) => jump match
                case Jump.GoTo(x) => Action.Jump.Goto(EnvDictionary.ask.!.targetsByName(x))
                case Jump.GoSub(x) => Action.Jump.Gosub(EnvDictionary.ask.!.targetsByName(x))
                case Jump.Return => Action.Jump.Return
                case Jump.Halt => Action.Jump.Halt
            Action(
              orderOfOccurence = num,
              unordered = Action.Accept(
                delayedInstructions = argInss,
                mutInstructions = mutInss1 ++ mutInss2,
                backtrackRegOpt = backtrackRegOpt,
                jump = jump,
              )
            )
          (juxRx :-> action).!

        case _ => jar.args.mapEff(interpret).!.foldJux.!


  private def interpretArgs(exprs: Vector[Expr]): (Rx, Vector[Register.General], Vector[DataInstruction]) !! Fx =
    `do`:
      val (rxs, regs, inss) = exprs.mapEff(interpretArg).!.unzip3
      (rxs.foldJux.!, regs.flatten, inss.flatten)


  private def interpretArg(expr: Expr): (Rx, Option[Register.General], Option[DataInstruction]) !! Fx =
    `do`:
      expr match
        case expr: StrLit => interpretArgSlice(expr).!
        case CaptureSlice(expr) => interpretArgSlice(expr).!
        case Decapture(expr) =>
          val rx = interpretDecaptured(expr).!
          (rx, None, None)
        case _ =>
          val (rx, reg) = interpretCaptured(expr).!
          (rx, Some(reg), None)


  private def interpretArgSlice(expr: Expr): (Rx, Option[Register.General], Option[DataInstruction]) !! Fx =
    //// Delay construction of String until Arrow is reached
    `do`:
      val (rx, markReg) = interpretSlice(expr).!
      val resultReg = RegisterFactory.freshGeneral(Type.String).!
      val captureIns = DataInstruction.CaptureSlice(resultReg, markReg)
      (rx, Some(resultReg), Some(captureIns))


  extension (thiz: Rx)
    private def :-->(ins: DataInstruction): Rx !! Fx =
      thiz :--> Vector(ins)

    private def :-->(inss: Vector[DataInstruction]): Rx !! Fx =
      `do`:
        val num = AcceptSerno.next.!
        (thiz :-> Action(num, Action.Transform(inss))).!
