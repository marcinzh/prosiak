package prosiak.generator.frontend.ast.expr

private [expr] enum Precedences:
  case Or
  case And
  case Arrow
  case Lookahead
  case Sep
  case Jux
  case Postfix
  case Prefix
  case Nullary
