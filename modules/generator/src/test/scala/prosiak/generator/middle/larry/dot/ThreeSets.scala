package prosiak.generator.middle.larry.dot
import prosiak.generator.middle.larry.grammar.{Terminal, NonTerminal, CFG}


final case class ThreeSets(
  nullable: Set[NonTerminal],
  firstSet: ThreeSets.MNTT,
  followSet: ThreeSets.MNTT,
)


object ThreeSets:
  type MNTT = Map[NonTerminal, Set[Terminal]]

  def fromCFG(cfg: CFG): ThreeSets =
    val dotKit = DotKit.make(cfg.rules)
    val nullable = Nullable.make(cfg, dotKit)
    val firstSet = FirstSet.make(cfg, dotKit, nullable)
    val followSet = FollowSet.make(cfg, dotKit, nullable, firstSet)
    ThreeSets(nullable.nonts, firstSet.nonts, followSet)

  def fromSample(cfg: CFG, sample: DotSample): ThreeSets =
    val nontsByName = cfg.nonTerminals.map(nt => nt.toString -> nt).toMap
    val termisByName = cfg.terminals.map:
      case t @ Terminal.Keyword(x) => x -> t
      case t @ Terminal.Eof => "$" -> t
      case _ => sys.error("impossible")
    .toMap
    def mapMap(m: Map[String, Set[String]]): MNTT = m.map { case (k, vs) => nontsByName(k) -> vs.map(termisByName) }
    ThreeSets(
      nullable = sample.nullable.map(nontsByName),
      firstSet = mapMap(sample.firstSet),
      followSet = mapMap(sample.followSet),
    )
