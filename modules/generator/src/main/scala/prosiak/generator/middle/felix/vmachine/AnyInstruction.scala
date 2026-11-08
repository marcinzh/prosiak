package prosiak.generator.middle.felix.vmachine


trait AnyInstruction


enum InputInstruction extends AnyInstruction:
  case Nop
  case Proceed
  case Accept
  case Backtrack(regOpt: Option[Register.LookaheadMarker])


enum StackInstruction extends AnyInstruction:
  case Nop
  case Push
  case Pop
