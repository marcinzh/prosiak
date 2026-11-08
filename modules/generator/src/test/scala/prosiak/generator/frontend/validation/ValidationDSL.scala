package prosiak.generator.frontend.validation
import org.scalactic.source.Position
import org.scalatest.matchers.should.Matchers
import prosiak.generator.Generator
import prosiak.generator.common.infra.{LogEntry, Error, Warning, Warning => WW}


trait ValidationDsl extends Matchers:
  type Result = (Vector[Error], Vector[Warning])

  extension (source: String)
    def run: Result =
      Generator.justLog(source)


  extension (r: Result)
    def ignoreUnused(x: String): Result =
      val (as, bs) = r._2.partition:
        case WW.UnusedRule(y) => x == y
        case WW.UnusedTarget(y) => x == y
        case WW.UnusedToken(y) => x == y
        case WW.UnusedKeyword(y) => x == y
        case WW.UnemittedToken(y) => x == y
        case _ => false
      if as.size == 1 then
        (r._1, bs)
      else
        r

    def ignoreUnusedWarning: Result = ignoreUnusedWarnings(1)

    def ignoreUnusedWarnings(n: Int): Result =
      val (as, bs) = r._2.partition:
        case WW.UnusedRule(_) | WW.UnusedTarget(_) | WW.UnusedToken(_) | WW.UnusedKeyword(_) => false
        case _ => true
      if bs.size == n then
        (r._1, as)
      else
        r

    infix def shouldHaveOnly(expected: PartialFunction[LogEntry, Any])(using pos: Position): Unit =
      val all: Vector[LogEntry] = r._1 ++ r._2
      all match
        case Vector(d) =>
          expected.lift(d) match
            case Some(_) => ()
            case None =>
              all.foreach(println)
              fail(s"unexpected log entry: $d")
        case _ =>
          all.foreach(println)
          fail(s"expected exactly one log entry, got errors=${r._1}, warnings=${r._2}")

    infix def shouldHaveOnly(e: Error)(using pos: Position): Unit =
      withClue("errors: ")(r._1 shouldEqual Vector(e))
      withClue("warnings: ")(r._2 shouldBe empty)

    infix def shouldHaveOnly(w: Warning)(using pos: Position): Unit =
      withClue("errors: ")(r._1 shouldBe empty)
      withClue("warnings: ")(r._2 shouldEqual Vector(w))

    def shouldBeClean(using pos: Position): Unit =
      val all: Vector[LogEntry] = r._1 ++ r._2
      if all.nonEmpty then
        all.foreach(println)
      r._1 shouldBe empty
      r._2 shouldBe empty
