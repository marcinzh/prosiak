package prosiak.generator.backend.combine
import prosiak.generator.frontend.ast.defn.Wall
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.patch.Patch
import prosiak.generator.backend.common.AbstractTemplate


private object Template extends AbstractTemplate.Scala:
  def apply(
    className: String,
    resultType: Type,
    lexicalObjectPart: Patch,
    lexicalClassPart: Patch,
    syntacticalObjectPart: Patch,
    syntacticalClassPart: Patch,
    header: Wall,
  ) =
    template"""
      $header
      object $className {
        $lexicalObjectPart

        $syntacticalObjectPart
      }

      class $className(tokenQueueSize: Int = 128, errorLogSize: Int = 100) extends prosiak.runtime.Combine[$resultType] {
        override val errorLog: prosiak.runtime.ErrorLog = new prosiak.runtime.ErrorLog(errorLogSize)
        override val parser: CustomParser = new CustomParser(errorLog)
        override val tokenQueue: prosiak.runtime.TokenQueue = new prosiak.runtime.TokenQueue(parser, tokenQueueSize)
        override val lexer: CustomLexer = new CustomLexer(tokenQueue, errorLog)

        $lexicalClassPart

        $syntacticalClassPart
      }
      """