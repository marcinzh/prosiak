package prosiak.generator.frontend.ast


trait HasCapturableName:
  val name: String

  def isCapturable = !(
    name.forall(ch => ch.isUpper || ch.isDigit || (ch == '_')) &&
    name.dropWhile(_ == '_').headOption.map(_.isUpper).getOrElse(false)
  )
