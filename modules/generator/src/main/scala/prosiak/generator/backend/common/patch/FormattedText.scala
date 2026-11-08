package prosiak.generator.backend.common.patch


type FormattedText = Vector[FormattedText.Element]

object FormattedText:
  enum Element:
    case Line(text: String)
    case Indented(contents: FormattedText)

  object Element:
    def apply(text: String): Element = Element.Line(text)