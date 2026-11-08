package prosiak.generator.middle.felix.rx
import prosiak.generator.middle.felix.vmachine.{DataInstruction, MutInstruction, StackInstruction, AnyInstruction, Register}


final class Action(val orderOfOccurence: Int, val unordered: Action.Unordered) extends Ordered[Action]:
  override def toString: String = s"@$orderOfOccurence $unordered"
  override def compare(that: Action): Int = orderOfOccurence compare that.orderOfOccurence


object Action:
  sealed trait Unordered


  final case class Transform(dataInstructions: Vector[DataInstruction]) extends Unordered:
    override def toString: String = dataInstructions.mkString("⟦", "; ", "⟧")
    def |*|(that: Transform): Transform = Transform(dataInstructions ++ that.dataInstructions)

  object Transform:
    val empty = Transform(Vector())


  final case class Accept(
    delayedInstructions: Vector[DataInstruction],
    mutInstructions: Vector[MutInstruction],
    backtrackRegOpt: Option[Register.LookaheadMarker],
    jump: Jump,
  ) extends Unordered:
    override def toString: String =
      val d = if delayedInstructions.isEmpty then Nil else
        List(delayedInstructions.mkString("⦇", "; ", "⦈"))
      val m = if mutInstructions.isEmpty then Nil else
        List(mutInstructions.mkString("⦃", "; ", "⦄"))
      val b = backtrackRegOpt.map(r => List(s"<|${r.name}|>")).getOrElse(Nil)
      val j = List(jump.toString)
      (d ++ m ++ b ++ j).mkString(" ")

    def allInstructions = delayedInstructions ++ mutInstructions :+ jump.instruction


  enum Jump:
    case Goto(start: Int)
    case Gosub(start: Int)
    case Return
    case Halt

    def instruction: StackInstruction =
      this match 
        case Halt => StackInstruction.Nop
        case Return => StackInstruction.Pop
        case Goto(i) => StackInstruction.Nop
        case Gosub(i) => StackInstruction.Push
