package prosiak.generator.common.data.character
import turbolift.typeclass.PlusZero
import prosiak.generator.common.data.interval.{Interval, IntervalSet}


final case class FuzzyChar private(val iset: IntervalSet) extends Ordered[FuzzyChar]:
  override def compare(that: FuzzyChar): Int = iset.compare(that.iset)

  def isEmpty: Boolean = iset.isEmpty
  def nonEmpty: Boolean = !isEmpty
  def hasEof: Boolean = iset.contains(-1)

  def &(that: FuzzyChar): FuzzyChar = FuzzyChar(iset & that.iset)
  def |(that: FuzzyChar): FuzzyChar = FuzzyChar(iset | that.iset)
  def ~(that: FuzzyChar): FuzzyChar = FuzzyChar(iset ~ that.iset)

  override def toString =
    val a = FuzzyChar.Pretty(this)
    val b = FuzzyChar.Pretty(FuzzyChar.FullWithEof ~ this)
    if a.size <= b.size then
      s"'$a'"
    else
      s"~'$b'"


object FuzzyChar:
  def apply(ch: Char): FuzzyChar = FuzzyChar(IntervalSet(ch.toInt))
  def apply(ch1: Char, ch2: Char): FuzzyChar = FuzzyChar(IntervalSet(ch1.toInt, ch2.toInt))
  def apply(ch: CodePoint): FuzzyChar = FuzzyChar(IntervalSet(ch.toInt))
  def apply(ch1: CodePoint, ch2: CodePoint): FuzzyChar = FuzzyChar(IntervalSet(ch1.toInt, ch2.toInt))
  def range(i: Int, j: Int): FuzzyChar = FuzzyChar(CodePoint(i), CodePoint(j))
  val Eof: FuzzyChar = FuzzyChar(IntervalSet(-1))
  val Empty: FuzzyChar = FuzzyChar(IntervalSet.Empty)
  val FullWithEof: FuzzyChar = FuzzyChar(IntervalSet(-1, 0x10ffff))
  val FullWithoutEof: FuzzyChar = FuzzyChar(IntervalSet(0, 0x10ffff))

  given PlusZero[FuzzyChar] = new:
    def zero = Empty
    def plus(a: FuzzyChar, b: FuzzyChar) = a | b

  extension (thiz: IterableOnce[FuzzyChar])
    def foldUnion: FuzzyChar = thiz.iterator.foldLeft(FuzzyChar.Empty)(_ | _)
    def foldIntersection: FuzzyChar = thiz.iterator.foldLeft(FuzzyChar.FullWithEof)(_ & _)


  extension (thiz: Vector[FuzzyChar])
    def sliceAndDice: Vector[Vector[FuzzyChar]] = thiz.map(_.iset).sliceAndDice.map(_.map(FuzzyChar(_)))


  object Pretty:
    private val namedCharMap: Map[Int, String] =
      (
        (-1, "%eof") ::
        List(
          ('\'', "\\'"),
          ('\\', "\\\\"),
          ('\n', "\\n"),
          ('\r', "\\r"),
          ('\t', "\\t"),
          (' ', "\\_"),
        ).map { case (a, b) => (a.toInt, b) }
      )
      .toMap

    private val namedChar = namedCharMap.keys.map(i => FuzzyChar(CodePoint(i))).foldUnion
    private val unprintableChar1 = (FuzzyChar.range(0, 0x20) ~ namedChar)
    private val unprintableChar2 = FuzzyChar.range(127, 0x10ffff)
    private val unprintableChar = unprintableChar1 | unprintableChar2
    private val alphanumChar = FuzzyChar('a', 'z') | FuzzyChar('A', 'Z') | FuzzyChar('0', '9')
    private val otherChar = FuzzyChar.FullWithEof ~ (namedChar | unprintableChar1 | unprintableChar2 | alphanumChar)

    def apply(ch: FuzzyChar): String =
      val (part1, part2) =
        if (unprintableChar ~ ch).isEmpty then
          ("<?>", "")
        else
          val part1 = (ch & unprintableChar1).iset.mkStr(n => "\\x%02X".format(n), "..", " ")
          val part2 = (ch & unprintableChar2).iset.mkStr(n => "\\u%04X".format(n), "..", " ")
          (part1, part2)
      val part3 = (ch & namedChar).iset.iterator.map(namedCharMap).mkString(" ")
      val part4 = (ch & alphanumChar).iset.mkStr(n => n.toChar.toString, "..", " ")
      val part5 = (ch & otherChar).iset.iterator.map(_.toChar).mkString(" ")
      List(part3, part4, part5, part1, part2).filter(_.nonEmpty).mkString(" ")
