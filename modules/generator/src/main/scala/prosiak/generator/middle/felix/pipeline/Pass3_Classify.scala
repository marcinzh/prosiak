package prosiak.generator.middle.felix.pipeline
import prosiak.generator.common.data.character.{FuzzyChar, CharClassCodec}
import prosiak.generator.middle.felix.automaton.RawDFA


object Pass3_Classify:
  def run(table: RawDFA.Table): CharClassCodec =
    val overlappingChars =
      (for
        s <- table.states
        tr <- s.transitions
      yield tr.on)
      .distinct

    val disjointCharGroups: Vector[Vector[FuzzyChar]] = overlappingChars.sliceAndDice

    val disjointChars: Vector[FuzzyChar] =
      val legal = disjointCharGroups.flatten.distinct.sorted
      val illegal = FuzzyChar.FullWithEof ~ legal.foldUnion
      val legal2 = if illegal.isEmpty then legal else legal :+ illegal
      val (withEof, withoutEof) = legal2.partition(_.hasEof)
      assert(withEof.size == 1)
      withEof ++ withoutEof

    val disjointEncoder = disjointChars.zipWithIndex.toMap

    val overlappingEncoder = 
      (for
        (ch, chs) <- overlappingChars zip disjointCharGroups
        ks = chs.map(disjointEncoder)
      yield ch -> ks)
      .toMap

    new CharClassCodec(
      disjointChars.size, 
      encoder = overlappingEncoder, 
      decoder = disjointChars(_),
    )
