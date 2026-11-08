package prosiak.generator
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.Generator
import prosiak.generator.frontend.validation.ValidationDsl


class FeatureTest extends AnyFunSpec with ValidationDsl:
  describe("Code frag"):
    it("empty"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree : ${} = () -> ${}
      """
      .run.shouldBeClean

    it("nested"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree : ${} = () -> ${a{b}c{{d}e}}
      """
      .run.shouldBeClean

    it("nested, multiline"):
      """
        %%lexis
        token = #foo
        #foo : ${} = "" -> ${}
        %%syntax
        tree : ${} = #foo -> ${ {
          %0
        } }
      """
      .run.shouldBeClean

    it("perc"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree : ${} = () -> ${a%b}
      """
      .run.shouldBeClean
