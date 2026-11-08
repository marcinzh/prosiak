package prosiak.generator.middle.larry.automaton
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.DumpFx
import prosiak.generator.middle.larry.grammar.{NonTerminal, Terminal}


object Dump:
  def apply(thiz: RawLR.Table): Unit !! DumpFx =
    val s2i = thiz.states.zipWithIndex.toMap
    DumpFx.banner("RawLR"):
      `do`:
        DumpFx.section(s"Statistics:"):
          `do`:
            DumpFx.line(s"${thiz.states.size} states").!
        .!
        for state <- thiz.states do
          DumpFx.section(s"State ${s2i(state)}"):
            `do`:
              DumpFx.tabulate("Items:"):
                `do`:
                  for item <- state.items do
                    val la = item.lookahead.toVector.map(_.toString).sorted.mkString(" ")
                    DumpFx.line(s"${item.dot.lhsToString}\t= ${item.dot.rhsToString}\t{$la}").!
              .!
              if state.transitions.exists(_._1.isInstanceOf[Terminal]) then
                DumpFx.tabulate("Transitions:"):
                  `do`:
                    for (symbol, state2) <- state.transitions do
                      symbol match
                        case termi: Terminal => DumpFx.line(s"${termi}\t-> ${s2i(state2)}").!
                        case _ => ()
                .!
              if state.transitions.exists(_._1.isInstanceOf[NonTerminal]) then
                DumpFx.tabulate("Gotos:"):
                  `do`:
                    for (symbol, state2) <- state.transitions do
                      symbol match
                        case nont: NonTerminal => DumpFx.line(s"${nont}\t-> ${s2i(state2)}").!
                        case _ => ()
                .!
          .!
          DumpFx.line.!


  def apply(thiz: AmbiguousLR.Table): Unit !! DumpFx =
    val s2i = thiz.states.zipWithIndex.toMap
    DumpFx.banner("AmbiguousLR"):
      `do`:
        DumpFx.section(s"Statistics:"):
          `do`:
            DumpFx.line(s"${thiz.states.size} states").!
        .!
        for state <- thiz.states do
          DumpFx.section(s"State ${s2i(state)}"):
            `do`:
              DumpFx.tabulate("Items:"):
                `do`:
                  for item <- state.items do
                    val la = item.lookahead.toVector.map(_.toString).sorted.mkString(" ")
                    DumpFx.line(s"${item.dot.lhsToString}\t= ${item.dot.rhsToString}\t{$la}").!
              .!
              if state.actions.nonEmpty then
                DumpFx.tabulate("Actions:"):
                  `do`:
                    for action <- state.actions do
                      action match
                        case (termi, AmbiguousLR.Shift(s)) => DumpFx.line(s"${termi}\t-> Shift ${s2i(s)}").!
                        case (termi, AmbiguousLR.Reduce(r)) => DumpFx.line(s"${termi}\t-> Reduce ${r.toStringNoIns}").!
                .!
              if state.gotos.nonEmpty then
                DumpFx.tabulate("Gotos:"):
                  `do`:
                    for (nont, state2) <- state.gotos do
                      DumpFx.line(s"${nont}\t-> ${s2i(state2)}").!
                .!
          .!
          DumpFx.line.!
