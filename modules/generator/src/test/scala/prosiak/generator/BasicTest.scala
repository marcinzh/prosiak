package prosiak.generator
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.FileExtensions._
import prosiak.generator.Generator


class BasicTest extends AnyFunSpec:
  List(
    "calc",
    "json",
  ).zipWithIndex.foreach: (sample, idx) =>
    describe(s"Sample grammar #$idx: $sample"):
      it(s"Just don't crash"):
        val src = s"$sample.prosiak".toResource.readString
        val _ = Generator.run(src)
        1 shouldEqual 1
