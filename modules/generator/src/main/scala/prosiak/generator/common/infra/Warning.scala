package prosiak.generator.common.infra
import prosiak.generator.SrcLoc
import prosiak.generator.common.TextExtensions._
import prosiak.generator.frontend.typ.Type


trait Warning extends LogEntry.Unsealed

object Warning:
  sealed trait WithSrcLoc extends Warning with LogEntry.WithSrcLoc

  final case class UninferredType(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Failed to infer type of `$name`."
  object UninferredType:
    def unapply(thiz: UninferredType) = Some(thiz.name)

  final case class TypeCheckFailure(name: String, expected: Type, inferred: Type, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Rule `$name` expected expression type is $expected, but inferred is $inferred."
  object TypeCheckFailure:
    def unapply(thiz: TypeCheckFailure) = Some((thiz.expected, thiz.inferred))

  final case class TargetMustBeVoid(name: String, typ: Type, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Type of lexical target should be %Void. Rule `$name` expression type is $typ."
  object TargetMustBeVoid:
    def unapply(thiz: TargetMustBeVoid) = Some(thiz.typ)

  final case class CapturedVoid(name: String, index: Int, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Rule `$name` captures void at position %$index."
  object CapturedVoid:
    def unapply(thiz: CapturedVoid) = Some((thiz.name, thiz.index))

  final case class UnusedRule(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Unused rule: `$name`."
  object UnusedRule:
    def unapply(thiz: UnusedRule) = Some(thiz.name)

  final case class UnusedTarget(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Target `$name` is never jumped to."
  object UnusedTarget:
    def unapply(thiz: UnusedTarget) = Some(thiz.name)

  final case class UnusedToken(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Token `#$name` is not expected in the syntactical stage."
  object UnusedToken:
    def unapply(thiz: UnusedToken) = Some(thiz.name)

  final case class UnusedKeyword(text: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Keyword ${text.quote} is not expected in the syntactical stage."
  object UnusedKeyword:
    def unapply(thiz: UnusedKeyword) = Some(thiz.text)

  final case class UnemittedKeyword(text: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Keyword ${text.quote} is never emitted in the lexical stage."
  object UnemittedKeyword:
    def unapply(thiz: UnemittedKeyword) = Some(thiz.text)

  final case class UnemittedToken(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Token `#$name` is never emitted in the lexical stage."
  object UnemittedToken:
    def unapply(thiz: UnemittedToken) = Some(thiz.name)

  final case class HashtagMismatch(name: String, hashtagAtFirst: Boolean, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String =
      val s1 = if hashtagAtFirst then "#" else ""
      val s2 = if !hashtagAtFirst then "#" else ""
      s"Inconsistency between hashtag in reference `$s1$name` and the rule `$s2$name` it refers to."
  object HashtagMismatch:
    def unapply(thiz: HashtagMismatch) = Some(thiz.name)

  final case class ShiftReduceConflict(sourceState: Int, token: String, shiftState: Int, reductions: Vector[String]) extends Warning:
    override def message: String =
      val ss = s"  1. Shift to state $shiftState"
      val rr = listReductions(2, reductions)
      s"Shift-Reduce conflict in state $sourceState on input $token.\n$ss\n$rr"
  object ShiftReduceConflict:
    def unapply(thiz: ShiftReduceConflict) = Some((thiz.token, thiz.reductions))

  final case class ReduceReduceConflict(sourceState: Int, token: String, reductions: Vector[String]) extends Warning:
    override def message: String =
      val rr = listReductions(1, reductions)
      s"Reduce-Reduce conflict in state $sourceState on input $token.\n$rr"
  object ReduceReduceConflict:
    def unapply(thiz: ReduceReduceConflict) = Some((thiz.token, thiz.reductions))

  private def listReductions(n: Int, reductions: Vector[String]): String =
    (for (r, i) <- reductions.zipWithIndex yield
      s"  ${n + i}. Reduce $r"
    ).mkString("\n")
