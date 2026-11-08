package prosiak.generator.frontend.validation
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.infra.{Error, Warning}


class LimitTest extends AnyFunSpec with ValidationDsl:
  describe(s"ParamOutOfBounds"):
    it("wrong"):
      """
        %%lexis
        token = "a" "b" "c" -> ${%3}
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Error.ParamOutOfBounds("token", 3, 3) => }

    it("correct"):
      """
        %%lexis
        token = "a" "b" "c" -> ${%2}
        %%syntax
        tree = ()
      """
      .run.shouldBeClean


  describe(s"AtMostOne"):
    describe(s"Jump"):
      it("wrong"):
        """
          %%lexis
          token = "" -> %goto token, %goto token
          %%syntax
          tree = ()
        """
        .run shouldHaveOnly { case Error.AtMostOne.Jump() => }

      it("correct"):
        """
          %%lexis
          %start token = "" -> %goto here
          %start here = %eof
          %%syntax
          tree = ()
        """
        .run.shouldBeClean

    describe(s"Transformer"):
      it("wrong"):
        """
          %%lexis
          %start token = <foo>
          foo : ${} = "a" "b" -> ${%0}, ${%1}
          %%syntax
          tree = ()
        """
        .run shouldHaveOnly { case Error.AtMostOne.Transformer() => }

      it("correct"):
        """
          %%lexis
          %start token = <foo>
          foo : ${} = "a" -> ${%0}
          %%syntax
          tree = ()
        """
        .run.shouldBeClean

    describe(s"Mutator"):
      it("wrong"):
        """
          %%lexis
          token = "" -> %do ${}, %do ${}
          %%syntax
          tree = ()
        """
        .run shouldHaveOnly { case Error.AtMostOne.Mutator() => }

      it("correct"):
        """
          %%lexis
          token = "" -> %do ${}
          %%syntax
          tree = ()
        """
        .run.shouldBeClean

