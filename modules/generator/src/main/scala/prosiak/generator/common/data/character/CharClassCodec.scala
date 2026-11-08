package prosiak.generator.common.data.character
import prosiak.generator.common.data.interval.Interval


final case class CharClassCodec(
  val classCount: Int,
  val encoder: FuzzyChar => Vector[Int],
  val decoder: Int => FuzzyChar
):
  //// `Eof` **MUST** belong to the class #0
  require(decoder(0).hasEof)

  def range = 0 until classCount

  def abbreviated: Int => String =
    if range.isEmpty then
      (_ : Int) => "" 
    else
      val longest = range.maxBy(i => decoder(i).toString.size)
      (i : Int) => if i == longest then "<otherwise>" else decoder(i).toString


  private def intervalsOfSubset(subsetChar: FuzzyChar): Vector[(Interval, Int)] =
    (for
      k <- range
      ch = decoder(k)
      ch2 = ch & subsetChar
      if ch2.nonEmpty
      interval <- ch2.iset.intervals
    yield (interval, k))
    .toVector


  def makeFastClassifier: Vector[Int] =
    val m =
      (for 
        (ii, k) <- intervalsOfSubset(FuzzyChar.range(-1, 255))
        i <- ii
      yield (i, k))
      .toMap
    (0 to 255).map(m).toVector


  def makeSlowClassifier: (Vector[Int], Vector[Int]) =
    intervalsOfSubset(FuzzyChar.range(256, 0xffff))
      .map { case (ii, k) => (ii.from, k) }
      .unzip
