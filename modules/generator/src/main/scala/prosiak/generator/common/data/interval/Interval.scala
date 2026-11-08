package prosiak.generator.common.data.interval


// Never empty
final case class Interval(from: Int, to: Int) extends Ordered[Interval] with Iterable[Int]:
  require(from <= to)

  override def size: Int = to - from + 1
  def until = to + 1
  def isSingleton: Boolean = from == to
  def isSubsetOf(that: Interval): Boolean = that.from <= from && to <= that.to

  override def compare(that: Interval) = { val n = from - that.from; if (n != 0) n else to - that.to }

  def contains(elem: Int): Boolean = from <= elem && elem <= to
  override def iterator: Iterator[Int] = from.to(to).iterator

  def mkStr(cvt: Int => String, sep: String, sep2: String): String =
    val a = cvt(from)
    val b = cvt(to)
    size match
      case 1 => a
      case 2 => s"$a$sep2$b"
      case _ => s"$a$sep$b"


object Interval:
  def apply(x: Int): Interval = Interval(x, x)
