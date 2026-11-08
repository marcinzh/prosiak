package prosiak.generator.backend.felix
import scala.util.chaining._
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{ReaderEffect, WriterEffectK}
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.common.infra.Invalid
import prosiak.generator.frontend.ast.action.{Code, CodeFrag, Mutator, Emitter}
import prosiak.generator.frontend.typ.Type
import prosiak.generator.middle.felix.automaton.FinalDFA
import prosiak.generator.middle.felix.vmachine.{Register, DataInstruction, MutInstruction, StackInstruction, InputInstruction}
import prosiak.generator.backend.common.TokenDictionary
import prosiak.generator.backend.common.language.{Language => L}


private object MakeSwitchBody:
  def apply(dfa: FinalDFA.Table, td: TokenDictionary): L.SwitchBody =
    dfa.actions.zipWithIndex.mapEff: (a, i) =>
      `do`:
        val stmts = doAction(a).handleWith(W.handler.justState).!
        L.BranchVoid(i, stmts)
    .handleWith(R.handler(td))
    .run
    .pipe(L.SwitchBody(_))

  private case object R extends ReaderEffect[TokenDictionary]
  private case object W extends WriterEffectK[Vector, L.Stmt]
  private type R = R.type
  private type W = W.type
  private type Fx = R & W

  private def doAction(action: FinalDFA.Action): Unit !! Fx = 
    action.instructions.foreachEff:
      case ins: DataInstruction => doDataIns(ins)
      case ins: MutInstruction => doMutIns(ins)
      case ins: InputInstruction => doInputIns(ins)
      case ins: StackInstruction => doStackIns(ins)

  extension (thiz: L.Stmt)
    private def tell = W.tell(thiz)

  private def doDataIns(ins: DataInstruction) =
    `do`:
      ins match
        case DataInstruction.Void(a) => doAssignment(a, L.VoidCtor()).!
        case DataInstruction.Clear(a) => L.ClearMemberVar(a.proName, a.typ).tell.!
        case DataInstruction.Move(a, b) => doAssignment(a, b.ref).!
        case DataInstruction.TupleCtor(a, bs) => doAssignment(a, L.TupleCtor(bs.map(_.ref))).!
        case DataInstruction.SliceStart(a) => doAssignmentFromFuncCall(a, "s", "proSliceStart").!
        case DataInstruction.SliceEnd(a) => doAssignmentFromFuncCall(a, "e", "proSliceEnd").!
        case DataInstruction.CaptureSlice(a, b) => doAssignmentFromFuncCall(a, "proCaptureSlice", b.ref("s"), b.ref("e")).!
        case DataInstruction.CaptureChar(a) => doAssignmentFromFuncCall(a, "proCaptureChar").!
        case DataInstruction.EmptyListCtor(a) => doAssignment(a, L.EmptyListCtor()).!
        case DataInstruction.AppendToList(a, b) => doAssignment(a, L.ListAppend(a.ref, b.ref)).!
        case DataInstruction.ListDtor(a, b) =>
          doAssignment(a, b.ref).!
          doAssignment(b, L.EmptyListCtor()).!
        case DataInstruction.NoneCtor(a) => doAssignment(a, L.NoneCtor()).!
        case DataInstruction.SomeCtor(a, b) => doAssignment(a, L.SomeCtor(b.ref)).!
        case DataInstruction.OptionDtor(a, b) =>
          doAssignment(a, b.ref).!
          doAssignment(b, L.NoneCtor()).!
        case DataInstruction.CallFunction(a, bs, c) =>
          val rhs = makeExprFromCode(c, bs)
          doAssignment(a, rhs).!
        case DataInstruction.MarkLookahead(a) => doAssignmentFromFuncCall(a, "proMark").!

  private def doMutIns(mut: MutInstruction): Unit !! Fx = 
    `do`:
      mut match
        case MutInstruction.Nop => ()
        case MutInstruction.Cut => callProc("proCut").!
        case MutInstruction.EmitKeyword(s) =>
          val id = R.ask.!.keywordToTokenId(s)
          val semVal = L.StringLit(s)
          doEmitToken(id, Type.String, semVal).!
        case MutInstruction.EmitHashtag(s, as, mc) =>
          val id = R.ask.!.hashtagToTokenId(s)
          val typ = R.ask.!.hashtagToType(s)
          val semVal = makeExprFromCodeOrElse(mc, as)(L.NullSemVal())
          doEmitToken(id, typ, semVal).!
        case MutInstruction.RaiseError(as, mc) =>
          val msg = makeExprFromCodeOrElse(mc, as)(L.StringLit("Lexical error"))
          callProc("proEmitError", msg).!
        case MutInstruction.Expected(ch) =>
          val msg = L.StringLit(ch.toString)
          callProc("proEmitExpectedError", msg).!
        case MutInstruction.CallProcedure(as, c) => W.tell(makeStmtFromCode(c, as)).!

  private def doInputIns(ins: InputInstruction) =
    `do`:
      ins match
        case InputInstruction.Nop => ()
        case InputInstruction.Proceed => callProc("proProceed").!
        case InputInstruction.Accept => callProc("proAccept").!
        case InputInstruction.Backtrack(None) => callProc("proBacktrack").!
        case InputInstruction.Backtrack(Some(r)) => callProc("proBacktrackToMarker", L.MemberVarRef(r.proName)).!

  private def doStackIns(ins: StackInstruction) =
    `do`:
      ins match
        case StackInstruction.Push => callProc("proPushState", L.NativeExpr("proLastState")).!
        case StackInstruction.Pop  => callProc("proPopState").!
        case StackInstruction.Nop  => ()

  //--------------------

  extension (reg: Register)
    private def ref: L.Expr = L.MemberVarRef(reg.proName)
    private def ref(suffix: String): L.Expr = L.MemberVarRef(reg.proNameWithSuffix(suffix))

  private def callProc(proName: String, args: L.Expr*) = W.tell(L.MemberProcCall(proName, args.toVector))

  private def doAssignmentFromFuncCall(to: Register, proName: String, args: L.Expr*) =
    W.tell(L.AssignMemberVar(to.proName, L.MemberFuncCall(proName, args.toVector)))

  private def doAssignmentFromFuncCall(to: Register, suffix: String, proName: String, args: L.Expr*) =
    W.tell(L.AssignMemberVar(to.proNameWithSuffix(suffix), L.MemberFuncCall(proName, args.toVector)))


  private def doAssignment(to: Register, from: L.Expr) = 
    W.tell(L.AssignMemberVar(to.proName, from))

  private def doEmitToken(tokenId: Int, typ: Type, semVal: L.Expr) = W.tell(L.MemberProcCallWithTypeArg("proEmitToken", typ, L.intLiteral(tokenId), semVal))

  private def makeExprFromCodeOrElse(codeOpt: Option[Code], regs: Vector[Register])(expr: => L.Expr): L.Expr =
    codeOpt match
      case Some(c) => makeExprFromCode(c, regs)
      case None => expr

  private def makeExprFromCode(code: Code, regs: Vector[Register]): L.Expr =
    L.NativeExpr(makeFragsFromCode(code, regs))

  private def makeStmtFromCode(code: Code, regs: Vector[Register]): L.Stmt =
    L.NativeBlock(makeFragsFromCode(code, regs))
  
  private def makeFragsFromCode(code: Code, regs: Vector[Register]): Vector[L.Frag] =
    code.frags.map:
      case CodeFrag.RawText(x) => L.RawText(x)
      case CodeFrag.ArgHole(i) => L.RawText(regs(i).proName)
      case CodeFrag.ArgStart(i) => Invalid()
      case CodeFrag.ArgEnd(i) => Invalid()
      case CodeFrag.Start => L.EmbedExpr(L.MemberFuncCall("proTokenStart"))
      case CodeFrag.End => L.EmbedExpr(L.MemberFuncCall("proTokenEnd"))
