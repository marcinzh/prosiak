package prosiak.generator.middle.larry.bisonlike
import prosiak.generator.middle.larry.grammar.{Symb, Terminal, NonTerminal}
import prosiak.generator.middle.larry.automaton.RawLR


object ProsiakToNorm:
  def apply(table: RawLR.Table): TableLR1 =
    TableLR1.make:
      for state <- table.states yield
        StateLR1.make:
          for item <- state.items yield
            transItem(item)

  private def transItem(item: RawLR.Item): ItemLR1 =
    val d = item.dot
    val (pre, post) = d.rule.rhs.splitAt(d.position)
    val la = item.lookahead
    ItemLR1.make(
      lhs = transSymb(d.rule.lhs),
      pre = pre.map(transSymb),
      post = post.map(transSymb),
      looka = la.toVector.map(transSymb)
    )

  private def transSymb(symb: Symb): String =
    symb match
      case Terminal.Eof => "$end"
      case Terminal.Hashtag(x) => x
      case NonTerminal.Original(x) => x
      case NonTerminal.Augmented(_) => "$accept"
      case _ => sys.error("impossible")
