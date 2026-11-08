package prosiak.generator.common
import Ordering.Implicits._


object MiscExtensions:
  extension [A, B, C](thiz: Map[A, B])
    def mapValuesFix(f: B => C) = thiz.view.mapValues(f).toMap


  extension [A, B](thiz: IterableOnce[(A, B)])
    def toMapSafe: Map[A, B] =
      thiz.iterator.foldLeft(Map[A, B]()):
        case (m, (a, b)) =>
          if !m.contains(a) then
            m.updated(a, b)
          else
            sys.error(s"Duplicate key: $a")


  extension (thiz: Int)
    def orElseCompare(that: => Int) = if thiz != 0 then thiz else that


  extension [T](thiz: Vector[T])
    def compareAll(that: Vector[T])(using Ordering[T]): Int = summon[Ordering[Vector[T]]].compare(thiz, that)
    def isDistinct: Boolean = thiz.size == thiz.distinct.size
    def isDistinctBy[S](f: T => S): Boolean = thiz.size == thiz.distinctBy(f).size
    def isSorted(using Ordering[T]): Boolean = (thiz.size <= 1) || thiz.sliding(2).forall { case Vector(a, b) => a <= b; case _ => ??? }
    def isSortedBy[S: Ordering](f: T => S): Boolean = (thiz.size <= 1) || thiz.map(f).sliding(2).forall { case Vector(a, b) => a <= b; case _ => ??? }
