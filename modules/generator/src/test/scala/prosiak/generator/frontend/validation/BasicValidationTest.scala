package prosiak.generator.frontend.validation
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.infra.{Error, Warning}
import prosiak.generator.frontend.ast.defn.StageKind.{Lexical, Syntactical}


class BasicValidationTest extends AnyFunSpec with ValidationDsl:
  describe(s"EmptyStage"):
    it("lexical"):
      """
        %%lexis
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly Error.EmptyStage(Lexical)

    it("syntactical"):
      """
        %%lexis
        token = %eof
        %%syntax
      """
      .run shouldHaveOnly Error.EmptyStage(Syntactical)

  describe(s"Undefined"):
    it("lexical"):
      """
        %%lexis
        token = foo
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Error.UndefinedRule("foo", Lexical) => }

    it("syntactical"):
      """
        %%lexis
        token = %eof
        %%syntax
        tree = foo
      """
      .run shouldHaveOnly { case Error.UndefinedRule("foo", Syntactical) => }

  describe(s"Separation of namespaces"):
    it("lexical rules vs. syntactical rules"):
      """
        %%lexis
        a = %eof
        %%syntax
        a = ()
      """
      .run.shouldBeClean

    it("token vocabulary vs. lexical rules"):
      """
        %%lexis
        %token #a : ${}
        a = %eof
        %%syntax
        b = ()
      """
      .run.shouldBeClean

    it("token vocabulary vs. syntactical rules"):
      """
        %%lexis
        %token #b : ${}
        a = %eof -> %emit #b ${}
        %%syntax
        b : ${} = #b
      """
      .run.shouldBeClean


  describe(s"AlreadyDefined"):

    it("lexical x2"):
      """
        %%lexis
        a = "1"
        a = "2"
        %%syntax
        b = ()
      """
      .run shouldHaveOnly { case Error.RuleAlreadyExists("a", Lexical) => }

    it("lexical x3"):
      """
        %%lexis
        a = "1"
        a = "2"
        a = "3"
        %%syntax
        b = ()
      """
      .run match
        case (Vector(
          Error.RuleAlreadyExists("a", Lexical),
          Error.RuleAlreadyExists("a", Lexical),
        ), Vector()) => ()
        case _ => fail("expected 2 errors")

    it("syntactical"):
      """
        %%lexis
        a = %eof
        %%syntax
        b = ()
        b = ()
      """
      .run shouldHaveOnly { case Error.RuleAlreadyExists("b", Syntactical) => }

    it("token x3"):
      """
        %%lexis
        %token #t
        %token #t
        %token #t
        a = %eof
        %%syntax
        b = ()
      """
      .run match
        case (Vector(
          Error.TokenAlreadyExists("t"),
          Error.TokenAlreadyExists("t"),
        ), Vector()) => ()
        case (xs, _) => fail(s"expected 2 errors, got ${xs.size}")

  describe(s"InvalidJumpTarget"):
    it("wrong: missing %start modifier"):
      """
        %%lexis
        %start token = "x" -> %goto target
        target = %eof
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Error.InvalidJumpTarget("target") => }

    it("correct"):
      """
        %%lexis
        %start token = "x" -> %goto target
        %start target = %eof
        %%syntax
        tree = ()
      """
      .run.shouldBeClean

  describe(s"Recursion"):
    it("self"):
      """
        %%lexis
        token = token
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Error.RecursiveRule("token") => }

    it("mutual"):
      """
        %%lexis
        bar = foo
        foo = bar
        %%syntax
        tree = ()
      """
      .run match
        case (Vector(
          Error.RecursiveRule("bar"),
          Error.RecursiveRule("foo"),
        ), Vector()) => ()
        case (xs, _) => fail(s"expected 2 errors, got ${xs.size}")

    it("allowed in syntactical stage"):
      """
        %%lexis
        token = %eof | #FOO
        #FOO = ""
        %%syntax
        foo : %Void = () | foo #FOO
      """
      .run.shouldBeClean


  describe(s"Useless"):
    it("UnemittedToken"):
      """
        %%lexis
        token = <"">
        %%syntax
        tree = #FOO
      """
      .run shouldHaveOnly { case Warning.UnemittedToken("FOO") => }

    it("UnemittedKeyword"):
      """
        %%lexis
        token = <"">
        %%syntax
        tree = "foo"
      """
      .run shouldHaveOnly { case Warning.UnemittedKeyword("foo") => }

    it("UnusedToken"):
      """
        %%lexis
        token = #FOO
        #FOO = ""
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Warning.UnusedToken("FOO") => }

    it("UnusedKeyword"):
      """
        %%lexis
        token = "" -> %keyword "foo"
        %%syntax
        tree = ()
      """
      .run shouldHaveOnly { case Warning.UnusedKeyword("foo") => }
