package prosiak.generator.frontend.validation
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.infra.{Error, Warning}


class StageSpecificTest extends AnyFunSpec with ValidationDsl:
  describe("Hashtag"):
    it("wrong: start rule"):
      """
        %%lexis
        token = %eof
        %%syntax
        #tree = ()
      """
      .run shouldHaveOnly { case Error.IllegalInStage.HashtagRule("tree") => }

    it("wrong: plain rule"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = foo
        #foo = ()
      """
      .run shouldHaveOnly { case Error.IllegalInStage.HashtagRule("foo") => }

  describe("CharSet"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = 'a'
      """
      .run shouldHaveOnly { case Error.IllegalInStage.CharSet("tree") => }

    it("correct"):
      """
        %%lexis
        token = <'a'>
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe("Eof"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = %eof
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Eof("tree") => }

  describe("Wildcard"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = _
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Wildcard("tree") => }

    it("correct"):
      """
        %%lexis
        token = <_>
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe("Keywords"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = () | %keyword
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Keywords("tree") => }

    it("correct"):
      """
        %%lexis
        token = %keyword
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe("CaptureSlice"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = [()]
      """
      .run shouldHaveOnly { case Error.IllegalInStage.CaptureSlice("tree") => }

  describe("Lookahead"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = () \ ()
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Lookahead("tree") => }

    it("correct"):
      """
        %%lexis
        token = "" \ "" -> ${}
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe(s"MultiPartAction"):
    it("correct"):
      """
        %%lexis
        token = "" -> %do ${}, %emit #FOO
        %%syntax
        tree = #FOO
      """
      .run.shouldBeClean

    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = () -> %yield ${}, %yield ${}
      """
      .run shouldHaveOnly { case Error.IllegalInStage.MultiPartAction("tree") => }

  describe("Emitter"):
    it("wrong"):
      """
        %%lexis
        %token #FOO
        token = %eof
        %%syntax
        tree = () -> %emit #FOO
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Emitter("tree") => }

    it("correct"):
      """
        %%lexis
        %token #FOO
        token = "" -> %emit #FOO
        %%syntax
        tree = #FOO
      """
      .run.shouldBeClean

  describe("Mutator"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = () -> %do ${}
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Mutator("tree") => }

    it("correct"):
      """
        %%lexis
        token = %eof -> %do ${}
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe("Jump"):
    it("wrong"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = () -> %goto tree
      """
      .run shouldHaveOnly { case Error.IllegalInStage.Jump("tree") => }

    it("correct"):
      """
        %%lexis
        token = %eof -> %goto token
        %%syntax
        tree = ()
      """
      .run.shouldBeClean


