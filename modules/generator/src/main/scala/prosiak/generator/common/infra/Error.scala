package prosiak.generator.common.infra
import prosiak.generator.SrcLoc
import prosiak.generator.frontend.ast.defn.{StageKind, ConfigMod}


trait Error extends LogEntry.Unsealed

object Error:
  sealed trait WithSrcLoc extends Error with LogEntry.WithSrcLoc

  final case class SyntaxError(errmsg: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Syntax error: $errmsg"
  object SyntaxError:
    def unapply(thiz: SyntaxError) = true

  final case class InvalidConfigModName(name: String) extends Error:
    override def message: String = s"Invalid configuration modifier name: `$name`"
  object InvalidConfigModName:
    def unapply(thiz: InvalidConfigModName) = Some(thiz.name)

  final case class InvalidConfigModType(typ: String) extends Error:
    override def message: String = s"Invalid configuration modifier type: `$typ`"
  object InvalidConfigModType:
    def unapply(thiz: InvalidConfigModType) = Some(thiz.typ)

  final case class EmptyStage(stageKind: StageKind) extends Error:
    override def message: String = s"No rule definitions found in the $stageKind stage."
  object EmptyStage:
    def unapply(thiz: EmptyStage) = Some(thiz.stageKind)

  final case class UndefinedRule(name: String, stageKind: StageKind, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Undefined $stageKind rule: `$name`."
  object UndefinedRule:
    def unapply(thiz: UndefinedRule) = Some((thiz.name, thiz.stageKind))

  final case class UndefinedToken(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Undefined token: `#$name`."
  object UndefinedToken:
    def unapply(thiz: UndefinedToken) = Some(thiz.name)

  final case class RuleAlreadyExists(name: String, stageKind: StageKind, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Rule `$name` is already defined in the $stageKind stage."
  object RuleAlreadyExists:
    def unapply(thiz: RuleAlreadyExists) = Some((thiz.name, thiz.stageKind))

  final case class TokenAlreadyExists(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Token `#$name` is already defined."
  object TokenAlreadyExists:
    def unapply(thiz: TokenAlreadyExists) = Some(thiz.name)

  final case class InvalidJumpTarget(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Invalid jump target: rule `$name` is not declared with `%start`."
  object InvalidJumpTarget:
    def unapply(thiz: InvalidJumpTarget) = Some(thiz.name)

  final case class RecursiveRule(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Rule `$name` is recursive."
  object RecursiveRule:
    def unapply(thiz: RecursiveRule) = Some(thiz.name)

  final case class NamelessEmitWithoutHashtag(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Rule `$name` uses nameless %emit, but is not defined as a token `#$name`."
  object NamelessEmitWithoutHashtag:
    def unapply(thiz: NamelessEmitWithoutHashtag) = Some(thiz.name)

  final case class TokenSemanticMismatch1(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Declared type of token `#$name`s differs from the type of its corresponding rule"
  object TokenSemanticMismatch1:
    def unapply(thiz: TokenSemanticMismatch1) = Some(thiz.name)

  final case class TokenSemanticMismatch2(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Declared type of token `#$name`s is incompatible with the way its's emitted"
  object TokenSemanticMismatch2:
    def unapply(thiz: TokenSemanticMismatch2) = Some(thiz.name)

  final case class TokenSemanticMismatch3(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Declared type of token `#$name`s is incompatible with the way its's matched"
  object TokenSemanticMismatch3:
    def unapply(thiz: TokenSemanticMismatch3) = Some(thiz.name)

  final case class TokenEmittedWithSemVal(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Token `#$name` needs definition, because it is emitted with semantic value."
  object TokenEmittedWithSemVal:
    def unapply(thiz: TokenEmittedWithSemVal) = Some(thiz.name)

  final case class TokenConsumedWithSemVal(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Token `#$name` needs definition, because it is consumed with semantic value."
  object TokenConsumedWithSemVal:
    def unapply(thiz: TokenConsumedWithSemVal) = Some(thiz.name)

  sealed abstract class IllegalInStage(val name: String, submessage: String, stageKind: String) extends WithSrcLoc:
    final override def message: String = s"Rule `$name`: $submessage is illegal in $stageKind stage."
  object IllegalInStage:
    sealed abstract class Lexical(_name: String, _submessage: String)              extends IllegalInStage(_name, _submessage, "lexical")
    sealed abstract class Syntactical(_name: String, _submessage: String)          extends IllegalInStage(_name, _submessage, "syntactical")
    final case class IndexedStart(_name: String, override val srcLoc: SrcLoc)      extends Lexical(_name, "%start(n)")
    final case class IndexedEnd(_name: String, override val srcLoc: SrcLoc)        extends Lexical(_name, "%end(n)")
    final case class HashtagRule(_name: String, override val srcLoc: SrcLoc)       extends Syntactical(_name, "token definition")
    final case class CharSet(_name: String, override val srcLoc: SrcLoc)           extends Syntactical(_name, "character-set literal")
    final case class Eof(_name: String, override val srcLoc: SrcLoc)               extends Syntactical(_name, "EOF")
    final case class Wildcard(_name: String, override val srcLoc: SrcLoc)          extends Syntactical(_name, "wildcard")
    final case class Keywords(_name: String, override val srcLoc: SrcLoc)          extends Syntactical(_name, "keyword emitter")
    final case class CaptureSlice(_name: String, override val srcLoc: SrcLoc)      extends Syntactical(_name, "text capture")
    final case class Lookahead(_name: String, override val srcLoc: SrcLoc)         extends Syntactical(_name, "lookahead operator")
    final case class MultiPartAction(_name: String, override val srcLoc: SrcLoc)   extends Syntactical(_name, "multi-part action")
    final case class Emitter(_name: String, override val srcLoc: SrcLoc)           extends Syntactical(_name, "emitter action")
    final case class Mutator(_name: String, override val srcLoc: SrcLoc)           extends Syntactical(_name, "mutator action")
    final case class Jump(_name: String, override val srcLoc: SrcLoc)              extends Syntactical(_name, "jump action")
    object HashtagRule     { def unapply(thiz: HashtagRule) = Some(thiz.name) }
    object CharSet         { def unapply(thiz: CharSet) = Some(thiz.name) }
    object Eof             { def unapply(thiz: Eof) = Some(thiz.name) }
    object Wildcard        { def unapply(thiz: Wildcard) = Some(thiz.name) }
    object Keywords        { def unapply(thiz: Keywords) = Some(thiz.name) }
    object CaptureSlice    { def unapply(thiz: CaptureSlice) = Some(thiz.name) }
    object Lookahead       { def unapply(thiz: Lookahead) = Some(thiz.name) }
    object MultiPartAction { def unapply(thiz: MultiPartAction) = Some(thiz.name) }
    object Emitter         { def unapply(thiz: Emitter) = Some(thiz.name) }
    object Mutator         { def unapply(thiz: Mutator) = Some(thiz.name) }
    object Jump            { def unapply(thiz: Jump) = Some(thiz.name) }

  sealed abstract class IllegalInContext(submessage: String) extends WithSrcLoc:
    final override def message: String = submessage
  object IllegalInContext:
    final case class Lookahead(override val srcLoc: SrcLoc) extends IllegalInContext("The `\\` operator may only be used on the left side of arrow operator.")
    final case class Separator(override val srcLoc: SrcLoc) extends IllegalInContext("The `/` operator may only be used in the argument of repetition operator.")
    object Lookahead { def unapply(thiz: Lookahead) = true }
    object Separator { def unapply(thiz: Separator) = true }

  final class NestedAccept(override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Accept-action can't be nested in another action"
  object NestedAccept:
    def unapply(thiz: NestedAccept) = true

  final class NestedAcceptByRef(name: String, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Inlining `$name` would lead to nesting of accept-action in another action"
  object NestedAcceptByRef:
    def unapply(thiz: NestedAcceptByRef) = true

  final case class ParamOutOfBounds(name: String, index: Int, count: Int, override val srcLoc: SrcLoc) extends WithSrcLoc:
    override def message: String = s"Index out of range: rule `$name` uses parameter %$index, while parameter count is ${count}"
  object ParamOutOfBounds:
    def unapply(thiz: ParamOutOfBounds) = Some((thiz.name, thiz.index, thiz.count))

  sealed abstract class AtMostOne(submessage: String) extends WithSrcLoc:
    final override def message: String = s"There can be at most one $submessage in a multi-part action."
  object AtMostOne:
    final case class Jump(override val srcLoc: SrcLoc)         extends AtMostOne("jump")
    final case class Transformer(override val srcLoc: SrcLoc)  extends AtMostOne("transformer")
    final case class Mutator(override val srcLoc: SrcLoc)      extends AtMostOne("%do")
    object Jump        { def unapply(thiz: Jump) = true }
    object Transformer { def unapply(thiz: Transformer) = true }
    object Mutator     { def unapply(thiz: Mutator) = true }

  final case class Other(override val message: String, override val srcLocOpt: Option[SrcLoc]) extends Error
