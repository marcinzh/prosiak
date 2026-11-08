package prosiak.generator.backend.felix
import prosiak.generator.frontend.ast.defn.Wall
import prosiak.generator.backend.common.language.Language.{ClassBody, SwitchBody}
import prosiak.generator.backend.common.AbstractTemplate


private object Template extends AbstractTemplate.Scala:
  def apply(
    className: String,
    stride: Int,
    stateTable: Vector[Short],
    actionTable: Vector[Short],
    fastCharClass: Vector[Byte],
    slowCharClassBST: Vector[Short],
    slowCharClassLUT: Vector[Byte],
    declareVars: ClassBody,
    switchBody: SwitchBody,
    classBody: Wall,
  ) =
    val objectPart = template"""
      object LexerBlueprint extends prosiak.runtime.Felix.Blueprint {
        override val proStateTable: Array[Short] = $stateTable
        override val proActionTable: Array[Short] = $actionTable
        override val proFastCharClass: Array[Byte] = $fastCharClass
        override val proSlowCharClassBST: Array[Short] = $slowCharClassBST
        override val proSlowCharClassLUT: Array[Byte] = $slowCharClassLUT
      }
      """

    val classPart = template"""
      final class CustomLexer(_tokenQueue: prosiak.runtime.TokenQueue, _errorLog: prosiak.runtime.ErrorLog) extends prosiak.runtime.Felix(_tokenQueue, _errorLog) {
        override val proActionTable = $className.LexerBlueprint.proActionTable
        override val proStateTable = $className.LexerBlueprint.proStateTable
        override val proFastCharClass = $className.LexerBlueprint.proFastCharClass
        override val proSlowCharClassBST = $className.LexerBlueprint.proSlowCharClassBST
        override val proSlowCharClassLUT = $className.LexerBlueprint.proSlowCharClassLUT

        //// {{ ----- Registers -----
        $declareVars
        //// }} ----- Registers -----

        //// {{ ----- User Code -----
        $classBody
        //// }} ----- User Code -----

        protected final override def proInnerLoop(): Unit = {
          val proLastState = proState
          val proIndex = proLastState * $stride + proCharClass
          val proAction = proActionTable(proIndex)
          this.proState = proStateTable(proIndex)

          (proAction: @scala.annotation.switch) match {
            $switchBody
          }
        }
      }
      """
    (objectPart, classPart)
