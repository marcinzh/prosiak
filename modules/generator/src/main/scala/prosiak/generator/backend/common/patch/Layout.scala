package prosiak.generator.backend.common.patch
import scala.StringContext.processEscapes
import turbolift.!!
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{StateEffect, WriterEffectK}
import prosiak.generator.common.TextExtensions._
import FormattedText.Element
import IndentAux._


object Layout:
  def interpolate(parts: Seq[String], args: Seq[Patch], isBlock: Boolean): Patch =
    require(parts.size == args.size + 1)
    val parts2 =
      if isBlock && parts.head.startsWith("\n") then
        parts.head.tail +: parts.tail
      else
        parts

    val interleaved = interleavePairs(parts2.map(processEscapes).toVector, args.toVector)
    makePatch(interleaved, isBlock)
    .run


  def pseudoInterpolate(mixedParts: Vector[String | Patch], isBlock: Boolean): Patch =
    val interleaved = interleaveMixed(mixedParts)
    makePatch(interleaved, isBlock)
    .run


  def concatNoSep(patches: Vector[Patch], isBlock: Boolean = false): Patch =
    patches match
      case Vector() => if isBlock then Patch.Surround.empty else Patch.Simple.empty
      case Vector(patch) => patch //@#@THOV use isBlock, convert Simple <-> Surround
      case _ => patches.reduce(_ `plus` _)


  def concatWithSep(patches: Vector[Patch], isBlock: Boolean = false): Patch =
    patches match
      case Vector() => if isBlock then Patch.Surround.empty else Patch.Simple.empty
      case Vector(patch) => patch //@#@THOV use isBlock, convert Simple <-> Surround
      case _ =>
        val interleaved = Interleaved(
          leading = None,
          inners = patches.init.map((_, ", ")),
          trailing = Some(patches.last),
        )
        makePatch(interleaved, isBlock)
        .run


  private def makePatch(interleaved: Interleaved, isBlock: Boolean): Patch !! Any =
    `do`:
      val items = splitAtEOLs(interleaved, isBlock).!
      val lines = 
        def f1(ls: Vector[Line[Interleaved]]) = 
          if isBlock && ls.nonEmpty && ls.last.content.isEmpty then ls.init else ls
        def f2(ls: Vector[Line[Interleaved]]) =
          ls.take(1).map(l => l.copy(indentOpt = None)) ++ ls.drop(1)
        f2(f1(makeLines(items, isBlock).!))
      val baseIndent = lines.collect { case Line(Some(n), _) => n }.minOption.getOrElse(0)
      val elements = makeDents(lines, baseIndent).!

      if isBlock then
        Patch.Surround("", elements, "")
      else
        import Element.{Line => L}
        elements match
          case Vector() => Patch.Simple.empty
          case Vector(L(s)) => Patch.Simple(s)
          case Vector(x) => Patch.Surround("", Vector(x), "")
          case _ => (elements.head, elements.last) match
            case (L(a), L(b)) => Patch.Surround(a, elements.tail.init, b)
            case (L(a), _) => Patch.Surround(a, elements.tail, "")
            case (_, L(b)) => Patch.Surround("", elements.init, b)
            case (_, _) => Patch.Surround("", elements, "")


  //---------- impl ----------


  private final case class Line[T](indentOpt: Option[Int], content: T)

  private final case class Interleaved(
    leading: Option[String],
    inners: Vector[(Patch, String)],
    trailing: Option[Patch],
  ):
    require(leading.forall(_.nonEmpty))
    require(inners.forall(_._2.nonEmpty))

    def isEmpty = leading.isEmpty && inners.isEmpty && trailing.isEmpty


  private object Interleaved:
    def apply(text: String): Interleaved = Interleaved(text.noneIfEmpty, Vector(), None)


  private def interleavePairs(texts: Vector[String], patches: Vector[Patch]): Interleaved =
    require(texts.size == patches.size + 1)
    val pairs = texts.init.zip(patches).flatMap { case (text, patch) => Vector(text, patch) }
    interleaveMixed(pairs :+ texts.last)

    
  private def interleaveMixed(parts: Vector[String | Patch]): Interleaved =
    val (leading, parts2) = prefixOfTexts(parts.toList)
    val (inners, trailing) =
      def loop(todos: List[String | Patch], pairAccum: Vector[(Patch, String)]): (Vector[(Patch, String)], Option[Patch]) =
        val (patchOpt, remaining1) = prefixOfPatches(todos)
        val (textOpt, remaining2) = prefixOfTexts(remaining1)
        (patchOpt, textOpt)  match
          case (Some(patch), Some(text)) => loop(remaining2, pairAccum :+ ((patch, text)))
          case _ => (pairAccum, patchOpt)
      loop(parts2, Vector())
    Interleaved(leading, inners, trailing)


  private def prefixOfPatches(parts: List[String | Patch]): (Option[Patch], List[String | Patch]) =
    def loop(todos: List[String | Patch], accum: Option[Patch]): (Option[Patch], List[String | Patch]) =
      todos match
        case "" :: more => loop(more, accum)
        case (patch: Patch) :: more =>
          val accum2 = accum match
            case None => Some(patch)
            case Some(patch0) => Some(patch0.plus(patch))
          loop(more, accum2)
        case _ => (accum, todos)
    loop(parts, None)


  private def prefixOfTexts(parts: List[String | Patch]): (Option[String], List[String | Patch]) =
    def loop(todos: List[String | Patch], accum: Option[String]): (Option[String], List[String | Patch]) =
      todos match
        case "" :: more => loop(more, accum)
        case (text: String) :: more =>
          val accum2 = accum match
            case None => Some(text)
            case Some(text0) => Some(text0 + text)
          loop(more, accum2)
        case _ => (accum, todos)
    loop(parts, None)


  private def splitAtEOLs(interleaved: Interleaved, isBlock: Boolean): Vector[Interleaved] !! Any =
    case object Accum extends WriterEffectK[Vector, Interleaved]
    case object Leading extends StateEffect[Option[String]]
    case object Inners extends StateEffect[Vector[(Patch, String)]]:
      def append(x: (Patch, String)) = modify(_ :+ x)
    type Fx = Inners.type & Leading.type & Accum.type

    `do`:
      val (leadingLeftover, innersLeftover) =
        `do`:
          interleaved.leading match
            case None => ()
            case Some(text) =>
              text.properSplit('\n') match
                case Vector() => sys.error("impossible")
                case segments =>
                  for segment <- segments.init do
                    Accum.tell(Interleaved(segment)).!
                  Leading.put(segments.last.noneIfEmpty).!

          for (patch, text) <- interleaved.inners do
            text.properSplit('\n') match
              case Vector() => sys.error("impossible")
              case Vector(_) => Inners.append((patch, text)).!
              case segments =>
                val leading = Leading.swap(segments.last.noneIfEmpty).!
                val inners = Inners.swap(Vector()).!
                val firstSegment = segments.head
                if firstSegment.isEmpty then
                  Accum.tell(Interleaved(leading, inners, Some(patch))).!
                else
                  Accum.tell(Interleaved(leading, inners :+ ((patch, firstSegment)), None)).!
                for segment <- segments.init.tail do
                  Accum.tell(Interleaved(segment)).!
        .handleWith(Leading.handler(None).justState)
        .handleWith(Inners.handler(Vector()))
        .!
      val interleaved2 = Interleaved(leadingLeftover, innersLeftover, interleaved.trailing)
      if !interleaved2.isEmpty then
        Accum.tell(interleaved2).!
    .handleWith(Accum.handler.justState)


  private def makeLines(items: Vector[Interleaved], isBlock: Boolean): Vector[Line[Interleaved]] !! Any =
    case object W extends WriterEffectK[Vector, Line[Interleaved]]
    type Fx = W.type
    //@#@THOV isCont & isBlock are unused, and yet it works
    def loop(todos: List[Interleaved], isCont: Boolean): Unit !! Fx =
      `do`:
        todos match
          case Nil => ()
          case interleaved :: more =>
            interleaved.leading match
              case None => W.tell(Line(None, interleaved)).!
              case Some(text) =>
                val (n, text2) = text.extractIndent
                val interleaved2 = interleaved.copy(leading = text2.noneIfEmpty)
                W.tell(Line(Some(n), interleaved2)).!
            loop(more, false).!
    loop(items.toList, isCont = !isBlock)
    .handleWith(W.handler.justState)


  private case object FormattedAccum extends WriterEffectK[Vector, Element]
  private type FormattedAccum = FormattedAccum.type


  private def makeFormatted(interleaved: Interleaved): Unit !! FormattedAccum =
    case object LineBuf extends StateEffect[String]:
      def append(x: String) = modify(_ ++ x)
    type Fx = LineBuf.type & FormattedAccum

    def doText(text: String): Unit !! Fx = LineBuf.append(text)
    def doPatch(patch: Patch): Unit !! Fx =
      `do`:
        patch match
          case Patch.Simple(a) => LineBuf.append(a).!
          case Patch.Surround(a, bs, c) =>
            val a2 = LineBuf.swap(c).! + a
            if a2.nonEmpty then
              FormattedAccum.tell(Element(a2)).!
            FormattedAccum.tells(bs).!

    `do`:
      if interleaved.isEmpty then
        FormattedAccum.tell(Element("")).!
      else
        val leftover =
          `do`:
            for text <- interleaved.leading do
              doText(text).!
            for (patch, text) <- interleaved.inners do
              doPatch(patch).!
              doText(text).!
            for patch <- interleaved.trailing do
              doPatch(patch).!
          .handleWith(LineBuf.handler("").justState).!
        if leftover.nonEmpty then
          FormattedAccum.tell(Element(leftover)).!


  private def makeDents(lines: Vector[Line[Interleaved]], baseIndent: Int): Vector[Element] !! Any =
    case object Indent extends StateEffect[Int]
    type Fx = Indent.type & FormattedAccum

    def loop(todos: List[Line[Interleaved]]): List[Line[Interleaved]] !! Fx =
      `do`:
        todos match
          case Nil => Nil
          case line :: more =>
            val currentIndent = Indent.get.!
            val diff = line.indentOpt.map(_ - baseIndent - currentIndent).getOrElse(0)
            if diff == 0 then
              makeFormatted(line.content).!
              loop(more).!
            else if diff > 0 then
              Indent.modify(_ + 1).!
              val (leftover, accum) = FormattedAccum.local(loop(todos)).!
              FormattedAccum.tell(FormattedText.Element.Indented(accum)).!
              loop(leftover).!
            else
              Indent.modify(_ - 1).!
              todos


    def outerLoop(todos: List[Line[Interleaved]]): Unit !! Fx =
      `do`:
        loop(todos).! match
          case Nil => ()
          case leftovers => outerLoop(leftovers).!

    outerLoop(lines.toList)
    .handleWith(Indent.handler(0).dropState)
    .handleWith(FormattedAccum.handler.justState)


  extension (thiz: String)
    def noneIfEmpty: Option[String] = if thiz.nonEmpty then Some(thiz) else None
