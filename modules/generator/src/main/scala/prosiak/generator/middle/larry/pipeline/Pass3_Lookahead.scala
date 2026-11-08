package prosiak.generator.middle.larry.pipeline
import turbolift.!!
import turbolift.bindless._
import turbolift.effects.MonoidalDependencyGraph
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.middle.larry.grammar.{CFG, Symb, Terminal}
import prosiak.generator.middle.larry.dot.{Dot, DotKit, FirstSet, Nullable}
import prosiak.generator.middle.larry.automaton.RawLR.{Table, Target, State, Item}


type Lookaheads = Item => Set[Terminal]


object Pass3_Lookahead:
  def run(cfg: CFG, dotKit: DotKit, table: Table): Lookaheads =
    val nullable = Nullable.make(cfg, dotKit)
    val firstSet = FirstSet.make(cfg, dotKit, nullable)
    val itemFinder = makeItemFinder(table)
    `do`:
      for target <- table.targets do
        visitTarget(target).!
      for state <- table.states do
        visitState(state, dotKit, nullable.dots, firstSet.dots, itemFinder).!
    .handleWith(Fx.handlers.local.justState)
    .run

  private case object Fx extends MonoidalDependencyGraph[Item, Set[Terminal]]
  private type Fx = Fx.type

  private type ItemFinder = State => Dot => Item
  
  private def makeItemFinder(table: Table): ItemFinder =
    table.states.iterator.map: s =>
      val m = s.items.iterator.map(i => i.dot -> i).toMapSafe
      s -> m
    .toMapSafe

  private def visitTarget(target: Target): Unit !! Fx =
    val i = target.state.items.find(item => item.dot.isFirst && (item.dot.rule.lhs == target.nont)).get
    Fx.incomingConst(i, Set(Terminal.Eof))

  private def visitState(s: State, dotKit: DotKit, nullable: Set[Dot], firstSet: Map[Dot, Set[Terminal]], ff: ItemFinder): Unit !! Fx =
    `do`:
      {
        val findItem: Dot => Item = ff(s)
        for
          i1 <- s.items
          (nt, d) <- i1.dot.nextNontDotOpt.toVector
          d2 <- dotKit.firstDotsOfNont(nt)
        do
          assert(s.items.exists(i => i.dot == d2))
          val i2 = findItem(d2)
          Fx.incomingConst(i2, firstSet(d)).!
          if nullable(d) then
            Fx.incoming(i2, i1).!
      }

      {
        val findItem: Map[Symb, Dot => Item] =
          s.transitions.iterator.map { case (a, b) => (a, ff(b)) }.toMapSafe
        for
          i1 <- s.items
          (symb, d2) <- i1.dot.nextSymbDotOpt.toVector
        do
          val i2 = findItem(symb)(d2)
          Fx.outgoing(i1, i2).!
      }
