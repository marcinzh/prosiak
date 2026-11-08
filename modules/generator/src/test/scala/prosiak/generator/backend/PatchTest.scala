package prosiak.generator.backend
import org.scalatest.funspec.AnyFunSpec
import org.scalatest.matchers.should.Matchers._
import prosiak.generator.backend.common.patch.Syntax._


class PatchTest extends AnyFunSpec:
  describe(s"basic"):
    it("inline"):
      inlin"aaa".toLines shouldEqual Vector("aaa")

    it("block"):
      block"aaa".toLines shouldEqual Vector("aaa")

  describe(s"single patch, multi lines"):
    it("block, 2 lines"):
      block"""aaa\nbbb""".toLines shouldEqual Vector("aaa", "bbb")

    it("block, 2 lines with indent and undent"):
      block"""aaa\n  bbb\nccc""".toLines shouldEqual Vector("aaa", "  bbb", "ccc")


  describe(s"concat"):
    it("inline 2"):
      val a = inlin"aaa"
      val b = inlin"bbb"
      Vector(a, b).concatNoSep.toLines shouldEqual Vector("aaabbb")

    it("inline 3"):
      val a = inlin"a\nb\nc"
      val b = inlin"d\ne\nf"
      Vector(a, b).concatNoSep.toLines shouldEqual Vector("a", "b", "cd", "e", "f")

    it("inline + block + inline"):
      val a = inlin"a\nb\nc"
      val b = block"d\ne\nf"
      val c = inlin"g\nh\ni"
      Vector(a, b, c).concatNoSep.toLines shouldEqual ('a' to 'i').map(_.toString).toVector

  describe(s"template"):
    it("inline-m { inline-s }"):
      val a = inlin"aaa"
      val b = inlin"""bbb(
        $a
      )"""
      b.toLines shouldEqual Vector("bbb(", "  aaa", ")")

    it("inline-m { inline-m }"):
      val a = inlin"""aaa[
        xxx
      ]"""
      val b = inlin"""bbb(
        $a
      )"""
      b.toLines shouldEqual Vector("bbb(", "  aaa[", "    xxx", "  ]", ")")


    it("inline-m { block }"):
      val a = block"aaa"
      val b = inlin"""bbb(
        $a
      )"""
      b.toLines shouldEqual Vector("bbb(", "  aaa", ")")


