package prosiak.generator.backend.common.patch


private object IndentAux:
  extension (thiz: String)
    def indentSize: Int = thiz.segmentLength(_ == ' ') / SPACES_PER_INDENT
    def dropIndent(size: Int): String = thiz.drop(size * SPACES_PER_INDENT)
    def extractIndent: (Int, String) =
      val n = thiz.indentSize
      (n, dropIndent(n))

  final val SPACES_PER_INDENT = 2
  final val ONE_INDENT = " " * SPACES_PER_INDENT
