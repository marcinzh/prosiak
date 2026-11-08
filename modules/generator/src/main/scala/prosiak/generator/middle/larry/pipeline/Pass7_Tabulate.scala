package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.middle.larry.grammar._
import prosiak.generator.middle.larry.automaton.AmbiguousLR.{Action, AmbigAction, Shift, Reduce}
import prosiak.generator.middle.larry.automaton.AmbiguousLR.{Table => Table1, Target => Target1, State => State1}
import prosiak.generator.middle.larry.automaton.FinalLR.{Table => Table2, Target => Target2, State => State2}
import prosiak.generator.middle.larry.automaton.FinalLR.{StateIndex, ActionIndex, NonTerminalIndex, ReductionIndex, Reduction}
import prosiak.generator.middle.larry.automaton.FinalLR


object Pass7_Tabulate:
  def run(oldTable: Table1, cfg: CFG): Table2 =
    val oldStateToIndex = oldTable.states.zipWithIndex.toMap.mapValuesFix(StateIndex.wrap)
    val nonTerminalToIndex = cfg.nonTerminals.zipWithIndex.toMap.mapValuesFix(NonTerminalIndex.wrap)

    val distinctRules = oldTable.states.flatMap(_.actions).collect { case (_, Reduce(r)) => r }.distinct
    val ruleToReductionIndex = distinctRules.zipWithIndex.toMap.mapValuesFix(ReductionIndex.wrap)

    val newReductions =
      distinctRules.map: rule =>
        Reduction(
          nonTerminal = nonTerminalToIndex(rule.lhs),
          popCount = rule.size,
          ins = rule.ins
        )

    def oldActionToNew(oldAction: Action): ActionIndex =
      oldAction match
        case Shift(s) => ActionIndex.makeShift(oldStateToIndex(s))
        case Reduce(r) => ActionIndex.makeReduction(ruleToReductionIndex(r))

    val newStates =
      oldTable.states.map: oldState =>
        val newGotos =
          val m = oldState.gotos.mapValuesFix(oldStateToIndex).withDefaultValue(StateIndex.wrap(-1))
          cfg.nonTerminals.map(m)
        val newActions = 
          val m = oldState.actions.mapValuesFix(oldActionToNew).withDefaultValue(ActionIndex.wrap(0))
          cfg.terminals.map(m)
        State2(newActions, newGotos)

    val newTargets =
      oldTable.targets.map: oldTarget =>
        Target2(
          nonTerminal = nonTerminalToIndex(oldTarget.nont),
          start = oldStateToIndex(oldTarget.state),
        )

    Table2(
      targets = newTargets,
      states = newStates,
      reductions = newReductions,
    )
