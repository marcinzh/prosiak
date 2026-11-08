package prosiak.generator.common.data.interval
import scala.collection.mutable.ListBuffer


private object IntervalOps:
  private def before(a: Interval, b: Interval) = a.to < b.from
  private def before1(a: Interval, b: Interval) = a.to + 1 < b.from
  private def overlap(a: Interval, b: Interval) = a.from < b.from && b.from <= a.to && a.to < b.to
  private def overlap1(a: Interval, b: Interval) = a.from < b.from && b.from <= a.to + 1 && a.to < b.to
  private def within(a: Interval, b: Interval) = b.from <= a.from && a.to <= b.to


  def union(xs: List[Interval], ys: List[Interval]): List[Interval] =
    val acc = new ListBuffer[Interval]

    def loop(as: List[Interval], bs: List[Interval]): Unit =
      (as, bs) match
        case (Nil, _) => acc ++= bs
        case (_, Nil) => acc ++= as
        case (a :: as2, b :: bs2) =>
          if a == b then            { acc += a; loop(as2, bs2) }
          else if (before1(a, b))   { acc += a; loop(as2, bs) }
          else if (before1(b, a))   { acc += b; loop(as, bs2) }
          else if (within(a, b))    loop(as2, bs)
          else if (within(b, a))    loop(as, bs2)
          else if (overlap1(a, b))  { val c = Interval(a.from, b.to); loop(as2, c::bs2) }
          else if (overlap1(b, a))  { val c = Interval(b.from, a.to); loop(c::as2, bs2) }
          else sys.error("impossible")
          
    loop(xs, ys)
    acc.toList


  def intersection(xs: List[Interval], ys: List[Interval]): List[Interval] =
    val acc = new ListBuffer[Interval]

    def loop(as: List[Interval], bs: List[Interval]): Unit =
      (as, bs) match
        case (Nil, _) => ()
        case (_, Nil) => ()
        case (a :: as2, b :: bs2) =>
          if a == b then              { acc += a; loop(as2, bs2) }
          else if before(a, b) then   loop(as2, bs)
          else if before(b, a) then   loop(as, bs2)
          else if within(a, b) then   { acc += a; loop(as2, bs) }
          else if within(b, a) then   { acc += b; loop(as, bs2) }
          else if overlap(a, b) then  { acc += Interval(b.from, a.to); loop(as2, bs) }
          else if overlap(b, a) then  { acc += Interval(a.from, b.to); loop(as, bs2) }
          else sys.error("impossible")

    loop(xs, ys)
    acc.toList


  def difference(xs: List[Interval], ys: List[Interval]): List[Interval] =
    val acc = new ListBuffer[Interval]

    def loop(as: List[Interval], bs: List[Interval]): Unit =
      (as, bs) match
        case (Nil, _) => ()
        case (_, Nil) => acc ++= as
        case (a :: as2, b :: bs2) =>
          if a == b then              loop(as2, bs2)
          else if within(a, b) then   loop(as2, bs)
          else if before(a, b) then   { acc += a; loop(as2, bs) }
          else if before(b, a) then   loop(as, bs2)
          else {
            if a.from < b.from then   { val c = Interval(a.from, b.from - 1); acc += c }
            if b.to < a.to then       { val c = Interval(b.to + 1, a.to); loop(c::as2, bs) }
            else                      loop(as2, bs)
          }

    loop(xs, ys)
    acc.toList
