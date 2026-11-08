package prosiak.generator.middle.felix.automaton
import prosiak.generator.middle.felix.vmachine.{Register, AnyInstruction}


/** Used in `RawDFA` and `FinalDFA` */
final case class Action(instructions: Vector[AnyInstruction]):
  override def toString: String =
    if instructions.isEmpty then
      "ℕ𝕆ℙ"
    else
      s"⦃${instructions.mkString("; ")}⦄"


object Action:
  def apply(instructions: AnyInstruction*): Action = Action(instructions.toVector)
