package prosiak.generator.backend.common.patch
import FormattedText.Element
import IndentAux._


enum Patch:
  case Simple(text: String)
  case Surround(pre: String, contents: FormattedText, post: String)

  def toLines: Vector[String] =
    this match
      case Patch.Simple(a) => Vector(a)
      case Patch.Surround(a, bs, c) =>
        def loop(todos: List[Element], indent: String, accum: Vector[String]): Vector[String] =
          todos match
            case Nil => accum
            case element :: more => element match
              case Element.Line(s) =>
                val s2 = if s.isEmpty then "" else indent + s
                loop(more, indent, accum :+ s2)
              case Element.Indented(xs) =>
                val accum2 = accum ++ loop(xs.toList, indent + ONE_INDENT, Vector())
                loop(more, indent, accum2)
        val xs = if a.nonEmpty then Vector(a) else Vector()
        val zs = if c.nonEmpty then Vector(c) else Vector()
        val ys = loop(bs.toList, "", Vector())
        xs ++ ys ++ zs


  def render: String = toLines.mkString("", "\n", "\n")


  def plus(that: Patch): Patch =
    (this, that) match
      case (Simple(a), Simple(b)) => Simple(a + b)
      case (Simple(a), Surround(b, cs, d)) => Surround(a + b, cs, d)
      case (Surround(a, bs, c), Simple(d)) => Surround(a, bs, c + d)
      case (Surround(a, bs, c), Surround(d, es, f)) =>
        val x = c + d
        val cds = if x.isEmpty then Vector() else Vector(FormattedText.Element.Line(x))
        Surround(a, bs ++ cds ++ es, f)



object Patch:
  object Simple:
    val empty = Simple("")

  object Surround:
    val empty = Surround("", Vector(), "")

  def raw(parts: Vector[String | Patch], isBlock: Boolean): Patch = Layout.pseudoInterpolate(parts, isBlock)
  
  def lines(texts: Vector[String]): Patch =
    val xs = texts.map(Element.Line(_))
    Patch.Surround("", xs, "")

  def emptyBlock = Patch.Surround("", Vector(), "")

  extension (thiz: Vector[Patch])
    def concatNoSep: Patch = Layout.concatNoSep(thiz)
    def concatWithSep: Patch = Layout.concatWithSep(thiz)

