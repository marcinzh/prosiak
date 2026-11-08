package prosiak.generator.backend.larry
import prosiak.generator.frontend.ast.action.{Code, CodeFrag}
import prosiak.generator.frontend.typ.Type
import prosiak.generator.middle.larry.vmachine.{Instruction, Selector}
import prosiak.generator.middle.larry.automaton.FinalLR.Reduction
import prosiak.generator.backend.common.language.{Language => L}


private object MakeSwitchBody:
  def apply(reductions: Vector[Reduction]): L.SwitchBody =
    L.SwitchBody:
      (for
        (r, idx) <- reductions.zipWithIndex
        expr = doIns(r.ins)
        stmts = Vector()
      yield L.BranchReturn(idx, stmts, expr))


  private def doIns(ins: Instruction): L.Expr =
    ins match
      case Instruction.Invoke(s, c)         => doCode(c, s)
      case Instruction.Error(s, c_?)        => ??? //@#@TODO
      case Instruction.PushVoid             => L.VoidCtor()
      case Instruction.SelectOne(s)         => untypedSelectedArgs(s).head
      case Instruction.ReduceTuple(s)       => L.TupleCtor(untypedSelectedArgs(s))
      case Instruction.PushNone             => L.NoneCtor()
      case Instruction.ReduceSome           => L.SomeCtor(untypedArg(0, 1))
      case Instruction.PushEmptyList        => L.EmptyListCtor()
      case Instruction.ReduceSingletonList  => L.SingletonListCtor(untypedArg(0, 1))
      case Instruction.AppendToList         => L.ListAppend(untypedListArg(0, 2), untypedArg(1, 2))
      case Instruction.AppendToListWithSep  => L.ListAppend(untypedListArg(0, 3), untypedArg(2, 3))

  extension (thiz: Selector)
    private def atIndex(i: Int): L.Expr =
      val n = thiz.depth
      require(0 <= i && i < n)
      L.intLiteral(i)

  private def untypedArg(i: Int, n: Int): L.Expr =
    require(0 <= i && i < n)
    L.MemberFuncCall("proArg", L.intLiteral(i))

  private def untypedArg(i: Int, s: Selector): L.Expr = L.MemberFuncCall("proArg", s.atIndex(i))
  private def typedArg(i: Int, n: Int, typ: Type): L.Expr = L.Cast(untypedArg(i, n), typ)
  private def typedArg(i: Int, s: Selector): L.Expr = L.Cast(untypedArg(i, s), s.types(i))
  private def untypedListArg(i: Int, n: Int) = typedArg(i, n, Type.List(Type.Top))
  private def untypedSelectedArgs(s: Selector) = s.indices.map(untypedArg(_, s))

  private def doCode(c: Code, s: Selector): L.Expr =
    L.NativeExpr(c.frags.map(doFrag(_, s)))

  private def doFrag(frag: CodeFrag, s: Selector): L.Frag = 
    frag match
      case CodeFrag.RawText(x) => L.RawText(x)
      case CodeFrag.ArgHole(i) => L.EmbedExpr(typedArg(i, s))
      case CodeFrag.ArgStart(i) => L.EmbedExpr(L.MemberFuncCall("proArgStart", s.atIndex(i)))
      case CodeFrag.ArgEnd(i) => L.EmbedExpr(L.MemberFuncCall("proArgEnd", s.atIndex(i)))
      case CodeFrag.Start => L.EmbedExpr(L.MemberFuncCall("proArgStart", s.atIndex(0)))
      case CodeFrag.End => L.EmbedExpr(L.MemberFuncCall("proArgEnd", s.atIndex(s.depth - 1)))
    
