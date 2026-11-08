package prosiak.generator.middle.larry.dot
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.middle.larry.grammar.CFG
import prosiak.generator.Generator


class DotTest extends AnyFunSpec:
  DotSample.registry.zipWithIndex.foreach: (source, idx) =>
    describe(s"Sample #$idx"):
      val sample = DotSampleParser(source)
      val cfg = parseGrammar(sample.grammar)
      val lhs = ThreeSets.fromCFG(cfg)
      val rhs = ThreeSets.fromSample(cfg, sample)
      it("Same Nullable sets") { lhs.nullable shouldEqual rhs.nullable }
      it("Same First sets") { lhs.firstSet shouldEqual rhs.firstSet }
      it("Same Follow sets") { lhs.followSet shouldEqual rhs.followSet }


  private def parseGrammar(source: String): CFG =
    Generator.justCFG:
      s"""
        %%lexis
          token = %keyword | %eof
        %%syntax
        $source
      """
