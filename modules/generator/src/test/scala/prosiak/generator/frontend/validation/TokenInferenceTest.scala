package prosiak.generator.frontend.validation
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.common.infra.{Error, Warning}


class InferenceTest extends AnyFunSpec with ValidationDsl:
  describe(s"InferTokens"):
    describe(s"Nameless %emit can infer token name from the context"):
      it("correct: nameless emit in hashtagged rule"):
        """
          %%lexis
          #token : ${} = "" -> %emit ${}
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("token").shouldBeClean

      it("wrong: nameless emit in rule without hashtag"):
        """
          %%lexis
          token = "" -> %emit ${}
          %%syntax
          tree = ()
        """
        .run shouldHaveOnly { case Error.NamelessEmitWithoutHashtag("token") => }

    describe(s"Token declaration and corresponding hashtagged rule must have the same type"):
      it("wrong, token declaration has type, but the hashtagged rule is typeless"):
        """
          %%lexis
          %token #foo : ${Int}
          token = #foo
          #foo = "" 
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch1("foo") => }

      it("wrong: token declaration is typeless, but the hashtagged rule has type"):
        """
          %%lexis
          %token #foo
          token = #foo
          #foo : ${Int} = "" -> %do ${}
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch1("foo") => }

      it("wrong: token declaration and the hashtagged rule have types, but they differ"):
        """
          %%lexis
          %token #foo : ${Int}
          token = #foo
          #foo : ${String} = "" -> %do ${}
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch1("foo") => }

      it("correct: token declaration and the hashtagged rule have the same type"):
        """
          %%lexis
          %token #foo : ${Int}
          token = #foo
          #foo : ${Int} = "" -> ${}
          %%syntax
          tree = <#foo>
        """
        .run.shouldBeClean

      it("correct (with explicit emit)"):
        """
          %%lexis
          %token #foo : ${Int}
          token = #foo
          #foo : ${Int} = "" -> %emit ${}
          %%syntax
          tree = <#foo>
        """
        .run.shouldBeClean

    describe(s"Token declaration can be inferred from emitter"):
      it("correct, token declaration is inferred"):
        """
          %%lexis
          token = "" -> %emit #foo
          %%syntax
          tree = ()
        """
        .run.ignoreUnusedWarning.shouldBeClean

      it("correct, token declaration already exists, and both sites are typeless"):
        """
          %%lexis
          %token #foo
          token = "" -> %emit #foo
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo").shouldBeClean

      it("wrong, token declaration has type, but emit is typeless"):
        """
          %%lexis
          %token #foo : ${}
          token = "" -> %emit #foo
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch2("foo") => }

      it("wrong, token declaration is typeless, but emit has semantic value"):
        """
          %%lexis
          %token #foo
          token = "" -> %emit #foo ${}
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch2("foo") => }

      it("wrong"):
        """
          %%lexis
          token = "" -> %emit #FOO ${}
          %%syntax
          tree = ()
        """
        .run.ignoreUnused("FOO") shouldHaveOnly { case Error.TokenEmittedWithSemVal("FOO") => }

    describe(s"Token declaration can be inferred from its occurence in syntactical rule"):
      it("correct: the token is typeless"):
        """
          %%lexis
          token = %eof
          %%syntax
          tree : ${} = #FOO -> ${}
        """
        .run.ignoreUnused("FOO").shouldBeClean

      it("wrong: the token is declared with type, but is consumed without semantic value"):
        """
          %%lexis
          %token #FOO : ${Int}
          token = %eof
          %%syntax
          tree : ${} = #FOO -> ${}
        """
        .run.ignoreUnused("FOO") shouldHaveOnly { case Error.TokenSemanticMismatch3("FOO") => }

      it("wrong: the token is declared typeless, but is consumed with semantic value"):
        """
          %%lexis
          %token #foo
          token = %eof
          %%syntax
          tree : ${} = #foo -> ${}
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenSemanticMismatch3("foo") => }

      it("wrong: the token is consumed with semantic value, but the declaration is missing"):
        """
          %%lexis
          token = %eof
          %%syntax
          tree : ${} = #foo -> ${}
        """
        .run.ignoreUnused("foo") shouldHaveOnly { case Error.TokenConsumedWithSemVal("foo") => }
