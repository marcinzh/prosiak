package prosiak.generator.middle.larry.dot
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.middle.larry.grammar.{Rule, Terminal, NonTerminal}


class DotKit(
  val allDots: Vector[Dot],
  val dotsPerRule: Map[Rule, Vector[Dot]],
  val firstDotsOfNont: Map[NonTerminal, Vector[Dot]]
)


object DotKit:
  def make(allRules: Vector[Rule]): DotKit =
    val baseIndices: Vector[Int] = allRules.map(r => r.rhs.size + 1).scanLeft(0)(_ + _).init

    val pairs: Vector[(Rule, Vector[Dot])] = 
      for
        (rule, baseIndex) <- allRules.zip(baseIndices)
        n = rule.rhs.size
        lastDot = new Dot(baseIndex + n, n, rule, None)
        dots = (0 until n).scanRight(lastDot) { case (i, d) => new Dot(baseIndex + i, i, rule, Some(d)) }
        pair = (rule, dots.toVector)
      yield pair

    val dotsPerRule = pairs.toMapSafe

    new DotKit(
      allDots = pairs.flatMap(_._2),
      dotsPerRule = dotsPerRule,
      firstDotsOfNont = allRules.groupMap(_.lhs)(rule => dotsPerRule(rule).head)
    )
