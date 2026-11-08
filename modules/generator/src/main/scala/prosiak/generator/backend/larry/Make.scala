package prosiak.generator.backend.larry
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.ConfigFx
import prosiak.generator.frontend.ast.defn.{Root, WallKind}
import prosiak.generator.middle.larry.grammar.CFG
import prosiak.generator.middle.larry.automaton.FinalLR
import prosiak.generator.backend.common.TokenDictionary
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.numeric.Syntax._


object Make:
  def apply(root: Root, cfg: CFG, lr: FinalLR.Table, td: TokenDictionary): (Patch, Patch) !! ConfigFx =
    `do`:
      val actionTable = lr.states.flatMap(_.actions).map(_.unwrap).toShorts("LR action table")
      val gotoTable = lr.states.flatMap(_.gotos).map(_.unwrap).toShorts("LR goto table")
      val reductionSymbols = lr.reductions.map(_.nonTerminal.unwrap).toShorts("LR reduction symbol table")
      val reductionSizes = lr.reductions.map(_.popCount).toBytes("LR reduction arity table")
      Template(
        className = ConfigFx.ask.!.name,
        actionStride = cfg.terminals.size,
        gotoStride = cfg.nonTerminals.size,
        actionTable = actionTable,
        gotoTable = gotoTable,
        reductionSymbols = reductionSymbols,
        reductionSizes = reductionSizes,
        switchBody = MakeSwitchBody(lr.reductions),
        classBody = root.wallsByKind(WallKind.BodySyntactical),
        tokenDictionary = td,
      )
