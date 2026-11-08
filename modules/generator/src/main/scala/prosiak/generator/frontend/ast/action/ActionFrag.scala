package prosiak.generator.frontend.ast.action
import prosiak.generator.common.data.OrderedEnum


enum ActionFrag extends OrderedEnum.Alike[ActionFrag]:
  case JustTransformer(just: Transformer)
  case JustMutator(just: Mutator)
  case JustEmitter(just: Emitter)
  case JustJump(just: Jump)

  override def compareAlike(that: ActionFrag): Int = 
    (this, that) match
      case (JustTransformer(a), JustTransformer(b)) => a `compare` b
      case (JustMutator(a), JustMutator(b)) => a `compare` b
      case (JustEmitter(a), JustEmitter(b)) => a `compare` b
      case (JustJump(a), JustJump(b)) => a `compare` b
      case _ => sys.error("impossible")

  override def toString: String =
    this match
      case JustTransformer(j) => j.toString
      case JustMutator(j) => j.toString
      case JustEmitter(j) => j.toString
      case JustJump(j) => j.toString

  def getCode: Option[Code] =
    this match
      case JustTransformer(j) => j.getCode
      case JustMutator(j) => j.getCode
      case JustEmitter(j) => j.getCode
      case _ => None

  def modCode(f: Code => Code): ActionFrag =
    this match
      case JustTransformer(j) => JustTransformer(j.modCode(f))
      case JustMutator(j) => JustMutator(j.modCode(f))
      case JustEmitter(j) => JustEmitter(j.modCode(f))
      case _ => this

object ActionFrag:
  def apply(t: Transformer): ActionFrag = JustTransformer(t)
  def apply(m: Mutator): ActionFrag = JustMutator(m)
  def apply(e: Emitter): ActionFrag = JustEmitter(e)
  def apply(j: Jump): ActionFrag = JustJump(j)
