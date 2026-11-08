package prosiak.generator.common.data.interval
import scala.collection.immutable.Set
import Ordering.Implicits._


final case class IntervalSet private (val intervals: List[Interval]) extends Iterable[Int] with Ordered[IntervalSet]:
  override def isEmpty = intervals.isEmpty
  override def size = intervals.foldLeft(0)(_ + _.size)
  def isSingleton = (intervals.size == 1) && intervals.head.isSingleton
  def isSubsetOf(that: IntervalSet): Boolean = (this ~ that).isEmpty
  def contains(x: Int): Boolean = intervals.exists(_.contains(x)) 

  def |(that: IntervalSet): IntervalSet = IntervalSet(IntervalOps.union(intervals, that.intervals))
  def &(that: IntervalSet): IntervalSet = IntervalSet(IntervalOps.intersection(intervals, that.intervals))
  def ~(that: IntervalSet): IntervalSet = IntervalSet(IntervalOps.difference(intervals, that.intervals))
  def +(that: Interval): IntervalSet = IntervalSet(IntervalOps.union(intervals, List(that)))
  def -(that: Interval): IntervalSet = IntervalSet(IntervalOps.difference(intervals, List(that)))

  override def iterator: Iterator[Int] = intervals.iterator.flatMap(_.iterator)
  override def compare(that: IntervalSet): Int = summon[Ordering[List[Interval]]].compare(intervals, that.intervals)
  override def toString: String = intervals.iterator.map(_.mkStr(_.toString, "..", ", ")).mkString("{", ",", "}")

  def mkStr(cvt: Int => String, sep: String, sep2: String) = intervals.iterator.map(_.mkStr(cvt, sep, sep2)).mkString(sep2)


object IntervalSet:
  def apply(i: Interval): IntervalSet = IntervalSet(i :: Nil)
  def apply(x: Int, y: Int): IntervalSet = apply(Interval(x, y))
  def apply(x: Int): IntervalSet = apply(Interval(x))
  val Empty = IntervalSet(Nil)

  extension (thiz: Vector[IntervalSet])
    def sliceAndDice: Vector[Vector[IntervalSet]] = thiz.map(cut1ByMany(_, thiz))

  private def cut1ByMany(x: IntervalSet, ys: Vector[IntervalSet]) : Vector[IntervalSet] = ys.foldLeft(Vector(x))(cut1By1)
  private def cut1By1(xs: Vector[IntervalSet], y: IntervalSet) : Vector[IntervalSet] =
    for
      x <- xs
      a = x & y
      b = x ~ y
      c <- Iterator(a, b)
      if c.nonEmpty
    yield c
