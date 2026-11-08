package prosiak.generator.backend
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.ConfigFx
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.middle.felix.automaton.FinalDFA
import prosiak.generator.middle.larry.automaton.FinalLR
import prosiak.generator.middle.larry.grammar.CFG
import prosiak.generator.backend.common.TokenDictionary
import prosiak.generator.backend.felix.{Make => MakeFelix}
import prosiak.generator.backend.larry.{Make => MakeLarry}
import prosiak.generator.backend.combine.{Make => MakeCombine}


object BackendPipeline:
  def run(
    root: Root,
    dfa: FinalDFA.Table,
    cfg: CFG,
    lr: FinalLR.Table
  ): String !! ConfigFx =
    `do`:
      val td = TokenDictionary.make(root)
      val lexicalPart = MakeFelix(root, dfa, td).!
      val syntacticalPart = MakeLarry(root, cfg, lr, td).!
      MakeCombine(root, td, lexicalPart, syntacticalPart).!.render
