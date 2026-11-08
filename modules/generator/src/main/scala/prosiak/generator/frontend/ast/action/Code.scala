package prosiak.generator.frontend.ast.action
import prosiak.generator.common.MiscExtensions._


final case class Code(frags: Vector[CodeFrag]) extends Ordered[Code]:
  override def compare(that: Code) = frags `compareAll` that.frags
  override def toString = frags.mkString("${", "", "}")
  
  def usedArgs: Set[Int] =
    frags.collect:
      case CodeFrag.ArgHole(i) => i
      case CodeFrag.ArgStart(i) => i
      case CodeFrag.ArgEnd(i) => i
    .toSet

  def modArgs(f: Int => Int) = 
    Code(frags.map:
      case CodeFrag.ArgHole(i) => CodeFrag.ArgHole(f(i)) 
      case CodeFrag.ArgStart(i) => CodeFrag.ArgStart(f(i)) 
      case CodeFrag.ArgEnd(i) => CodeFrag.ArgEnd(f(i)) 
      case x => x
    )

  //// Used in type annotations, where we expect only `RawText`.
  def justText: String = frags.mkString


object Code:
  def apply(frag: CodeFrag): Code = Code(Vector(frag))
  def apply(x: String): Code = Code(Vector(CodeFrag.RawText(x)))
  def select(i: Int): Code = Code(CodeFrag.ArgHole(i))
