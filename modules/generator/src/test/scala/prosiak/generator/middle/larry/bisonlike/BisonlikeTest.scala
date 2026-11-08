package prosiak.generator.middle.larry.bisonlike
import scala.util.chaining._
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.FileExtensions._
import prosiak.generator.Generator


class BisonlikeTest extends AnyFunSpec:
  describe(s"Comparing Prosiak's and Bison's outputs"):
    "json java".split(' ').zipWithIndex.foreach: (name, idx) =>
      describe(s"Sample grammar #$idx = $name"):
        val a = getBisonTable(name)
        val b = getProsiakTable(name)
        def getItems(t: TableLR1) = for { s <- t.states; i <- s.stateLR0.items } yield i
        def getLookaheads(t: TableLR1) = for { s <- t.states; i <- s.items } yield i.looka

        it("Same state count") { a.states.size shouldEqual b.states.size }
        it("Same item sets") { getItems(a) shouldEqual getItems(b) }
        it("Same lookahead sets") { getLookaheads(a) shouldEqual getLookaheads(b) }


  def getBisonTable(name: String): TableLR1 =
    val source = s"bisonlike/item_set/$name.txt".toResource.readString
    TableLR1.fromMultilineString(source)

  def getProsiakTable(name: String): TableLR1 =
    val source = s"bisonlike/grammar/$name.prosiak".toResource.readString
    val lr = Generator.justLR(source)
    ProsiakToNorm(lr)
