package prosiak.generator


/** Location of a segment in the grammar definition.
  *
  * Comes as a part of [[LogEntry]].
  * Used to make errors and warnings more descriptive.
  */
final case class SrcLoc(start: Int, end: Int, locator: SrcLoc.Locator):
  private var lazyRow: Int = 0
  private var lazyColumn: Int = 0

  /** Lazily computed using [[locator]].  */
  def row: Int = { force(); lazyRow }

  /** Lazily computed using [[locator]].  */
  def column: Int = { force(); lazyColumn }

  private def force(): Unit =
    if locator != null && lazyRow == 0 then
      val pos = locator.locate(start)
      lazyRow = pos.row
      lazyColumn = pos.column

  override def toString =
    val s = if locator == null || locator.source.isEmpty then "" else s":`${locator.source.slice(start, end)}`"
    s"$row:$column$s"


object SrcLoc:
  /** Coordinates obtained from `Locator.locate(offset)`. */
  final case class Position(row: Int, column: Int)

  /** Factory of [[SrcLoc]]. */
  final class Locator(val source: String):
    def make(start: Long, end: Long): SrcLoc = SrcLoc(start.toInt, end.toInt, this)

    private val rowStarts: Array[Int] =
      val n = source.size
      def loop(i: Int, accum: List[Int]): List[Int] =
        if i < n then
          val i2 = i + 1
          def i3 = if i2 < n && source(i2) == '\n' then i2 + 1 else i2
          source(i) match
            case '\n' => loop(i2, i2 :: accum)
            case '\r' => loop(i3, i2 :: accum)
            case _    => loop(i2, accum)
        else
          accum
      loop(0, List(0)).toArray.reverse

    def locate(offset: Int): Position =
      require(offset <= source.size)
      val row =
        val i = java.util.Arrays.binarySearch(rowStarts, offset)
        if i >= 0 then i else -i - 2
      val col = offset - rowStarts(row)
      Position(row + 1, col + 1)
