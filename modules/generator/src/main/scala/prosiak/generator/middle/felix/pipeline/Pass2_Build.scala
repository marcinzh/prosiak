package prosiak.generator.middle.felix.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.typeclass.Plus
import turbolift.typeclass.Syntax._
import turbolift.effects.{ReaderEffect, WriterEffectK, LazyMemoizerEffect}
import prosiak.generator.common.infra.ConfigFx
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.{Rx, RxKit, Action => Action1}
import prosiak.generator.middle.felix.normalizer.Normalizer
import prosiak.generator.middle.felix.normalizer.NormalizerOps._
import prosiak.generator.middle.felix.derivative.{Derive, DeriveNull, Partial, Footprint}
import prosiak.generator.middle.felix.vmachine.{StackInstruction, InputInstruction, MutInstruction, DataInstruction, Register}
import prosiak.generator.middle.felix.automaton.RawDFA.{Table, Target, State, Transition, Action => Action2}


object Pass2_Build:
  def run(rxKit: RxKit): Table !! (Normalizer & ConfigFx) =
    `do`:
      val targets =
        (0 until rxKit.starts.size).iterator.mapEff: index =>
          CurrentStart.localPut(index):
            `do`:
              val plainThunk = makeStartState(index).!
              val recoveryThunk = makeRecoveryState(index).!
              Target(plainThunk, recoveryThunk)
        .!
      val haltThunk = makeHaltState.!
      (targets, haltThunk)
    .handleWith(Memo.handler(makeState_Impl))
    .handleWith(Sink.handler)
    .handleWith(Derive.handler)
    .handleWith(DeriveNull.handler)
    .handleWith(CurrentStart.handler(-1))
    .handleWith(AllStarts.handler(rxKit.starts))
    .map:
      case ((targets, haltThunk), allStates) =>
        Table(allStates.reverse, targets, haltThunk)


  private final case class Accept(transform: Action1.Transform, justAccept: Action1.Accept):
    override def toString = s"$transform $justAccept"
    def allInstructions = transform.dataInstructions ++ justAccept.allInstructions

  private object Accept:
    def fallback(footprint: Footprint): Option[Accept] =
      footprint.acceptOpt.map(Accept(Action1.Transform.empty, _))

    def fallback(rx: Rx): Option[Accept] !! DeriveNull =
      `do`:
        DeriveNull(rx).!.unwrap.flatMap: foot =>
          foot.acceptOpt.map(Accept(foot.transform, _))


  private enum StateKey:
    case Plain(rx: Rx, acceptOpt: Option[Accept])
    case Recovery(startIndex: Int)
    case Halt
  import StateKey.{Plain, Recovery, Halt}

  private case object Memo extends LazyMemoizerEffect[StateKey, State]
  private case object Sink extends WriterEffectK[Vector, State]
  private case object AllStarts extends ReaderEffect[Vector[Rx]]
  private case object CurrentStart extends ReaderEffect[Int]
  private type Memo = Memo.type
  private type Sink = Sink.type
  private type AllStarts = AllStarts.type
  private type CurrentStart = CurrentStart.type
  private type Fx = Normalizer & Derive & DeriveNull & Memo & Sink & AllStarts & CurrentStart & ConfigFx


  private def makeState_Impl(key: StateKey): State !! Fx =
    `do`:
      val newState = key match
        case Plain(rx, acc) => makePlainState_Impl(rx, acc).!
        case Recovery(i) => makeRecoveryState_Impl(i).!
        case Halt => makeHaltState_Impl.!
      Sink.tell(newState).!
      newState


  private def makePlainState(rx: Rx, acceptOpt: Option[Accept]): (() => State) !! Fx = Memo.memo(Plain(rx, acceptOpt))
  private def makeRecoveryState(startIndex: Int): (() => State) !! Fx = Memo.memo(Recovery(startIndex))
  private def makeHaltState: (() => State) !! Fx = Memo.memo(Halt)


  private def makeStartState(startIndex: Int): (() => State) !! Fx =
    `do`:
      val rx = AllStarts.ask.!.apply(startIndex)
      val fallback = Accept.fallback(rx).!
      makePlainState(rx, fallback).!


  private def makeHaltState_Impl: State !! Fx =
    `do`:
      val transition = Transition(
        on = FuzzyChar.FullWithEof,
        action = Action2(InputInstruction.Nop),
        toThunk = makeHaltState.!,
      )
      State(transitions = Vector(transition), source = None)


  private def makeRecoveryState_Impl(startIndex: Int): State !! Fx =
    `do`:
      val expected = Derive(AllStarts.ask.!.apply(startIndex)).!.expectedChar
      val loopTransition = Transition(
        on = FuzzyChar.FullWithEof ~ expected,
        toThunk = makeRecoveryState(startIndex).!,
        action = Action2(InputInstruction.Proceed, InputInstruction.Accept),
      )
      val breakTransition = Transition(
        on = expected,
        toThunk = makeStartState(startIndex).!,
        action = Action2(InputInstruction.Accept),
      )
      State(transitions = Vector(breakTransition, loopTransition), source = None)


  private def makePlainState_Impl(rx: Rx, fallback: Option[Accept]): State !! Fx =
    `do`:
      val derivative = Derive(rx).!
      val plainTransitions = derivative.nonEmptyPartials.mapEff(makePlainTransition(_, fallback)).!
      val defaultTransitionOpt = makeDefaultTransition(derivative.expectedChar, fallback).!
      State(transitions = plainTransitions ++ defaultTransitionOpt, source = Some(rx))


  private def makePlainTransition(partial: Partial, oldFallback: Option[Accept]): Transition !! Fx =
    `do`:
      val sharedInss = partial.footprint.transform.dataInstructions
      val fallbackCandidate1 = Accept.fallback(partial.footprint)
      val fallbackCandidate2 = Accept.fallback(partial.rx).!
      val newFallback = fallbackCandidate1 orElse fallbackCandidate2
      val isDeadEnd = ConfigFx.ask.!.elimDead && Derive(partial.rx).!.expectedChar.isEmpty

      newFallback.orElse(oldFallback) match
        //// Dead-end implies non-null fallback is present.
        case Some(accept) if isDeadEnd =>
          val inputIns =
            val regOpt = accept.justAccept.backtrackRegOpt
            if !newFallback.isDefined || regOpt.isDefined then
              InputInstruction.Backtrack(accept.justAccept.backtrackRegOpt)
            else
              InputInstruction.Proceed
          //// Inline accept-action that would be generated in subsequent state.
          Transition(
            on = partial.char,
            toThunk = makeJump(accept).!,
            action = Action2(
              sharedInss ++
              Vector(inputIns) ++ 
              accept.allInstructions ++
              Vector(InputInstruction.Accept)
            ),
          )                  

        case _ => newFallback match
          case None =>
            Transition(
              on = partial.char,
              toThunk = makePlainState(partial.rx, oldFallback).!,
              action = Action2(sharedInss :+ InputInstruction.Proceed),
            )
          case Some(accept) =>
            val cutInss = if accept.justAccept.backtrackRegOpt.isDefined then Vector() else Vector(MutInstruction.Cut)
            Transition(
              on = partial.char,
              toThunk = makePlainState(partial.rx, newFallback).!,
              action = Action2(
                sharedInss ++
                Vector(InputInstruction.Proceed) ++
                cutInss
              ),
            )


  private def makeDefaultTransition(expected: FuzzyChar, fallback: Option[Accept]): Option[Transition] !! Fx =
    `do`:
      if expected == FuzzyChar.FullWithEof then
        None
      else
        val unexpected = FuzzyChar.FullWithEof ~ expected
        Some:
          fallback match
            case None =>
              //// Emit error and jump to recovery state
              Transition(
                on = unexpected,
                toThunk = makeRecoveryState(CurrentStart.ask.!).!,
                action = Action2(Vector(
                  MutInstruction.Expected(expected),
                  InputInstruction.Accept,
                )),
              )
            case Some(accept) =>
              //// Backtrack to last accept state
              Transition(
                on = unexpected,
                toThunk = makeJump(accept).!,
                action = Action2(
                  Vector(InputInstruction.Backtrack(accept.justAccept.backtrackRegOpt)) ++
                  accept.allInstructions ++
                  Vector(InputInstruction.Accept)
                ),
              )                  


  private def makeJump(accept: Accept): (() => State) !! Fx =
    accept.justAccept.jump match
      case Action1.Jump.Halt => makeHaltState
      case Action1.Jump.Return => makeHaltState
      case Action1.Jump.Goto(i) => makeStartState(i)
      case Action1.Jump.Gosub(i) => makeStartState(i)
