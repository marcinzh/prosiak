package prosiak.generator.backend.felix
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.ConfigFx
import prosiak.generator.frontend.ast.defn.{Root, WallKind}
import prosiak.generator.frontend.typ.Type
import prosiak.generator.middle.felix.automaton.FinalDFA
import prosiak.generator.middle.felix.vmachine.Register
import prosiak.generator.backend.common.TokenDictionary
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.numeric.Syntax._
import prosiak.generator.backend.common.language.Language.{MemberVarDefn, ClassBody}

object Make:
  def apply(root: Root, dfa: FinalDFA.Table, td: TokenDictionary): (Patch, Patch) !! ConfigFx =
    `do`:
      val transitions = dfa.states.flatMap(_.transitions)
      
      val (slow1, slow2) = dfa.codec.makeSlowClassifier
      
      val declareVars =
        ClassBody:
          dfa.registers.sortBy(_.kind.ordinal).flatMap: reg =>
            val typ = reg match
              case Register.General(_, _, typ) => typ
              case Register.LookaheadMarker(_, _) => Type.Int
              case Register.SliceMarker(_, _) => Type.Int
              case Register.ListAccumulator(_, _, typ) => Type.List(typ)
              case Register.OptionAccumulator(_, _, typ) => Type.Option(typ)
            reg match
              case Register.SliceMarker(_, _) =>
                Vector(
                  MemberVarDefn(reg.proNameWithSuffix("s"), typ),
                  MemberVarDefn(reg.proNameWithSuffix("e"), typ),
                )
              case _ => Vector(MemberVarDefn(reg.proName, typ))

      Template(
        className = ConfigFx.ask.!.name,
        stride = dfa.codec.classCount,
        stateTable = transitions.map(_.to).toShorts("DFA state table"),
        actionTable = transitions.map(_.action).toShorts("DFA action table"),
        fastCharClass = dfa.codec.makeFastClassifier.toBytes("Fast char class LUT"),
        slowCharClassBST = slow1.toShorts("Slow char class BST"),
        slowCharClassLUT = slow2.toBytes("Slow char class LUT"),
        declareVars = declareVars,
        switchBody = MakeSwitchBody(dfa, td),
        classBody = root.wallsByKind(WallKind.BodyLexical),
      )
