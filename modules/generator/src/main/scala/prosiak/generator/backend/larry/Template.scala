package prosiak.generator.backend.larry
import prosiak.generator.frontend.ast.defn.Wall
import prosiak.generator.backend.common.language.Language.SwitchBody
import prosiak.generator.backend.common.{AbstractTemplate, TokenDictionary}


private object Template extends AbstractTemplate.Scala:
  def apply(
    className: String,
    actionStride: Int,
    actionTable: Vector[Short],
    gotoStride: Int,
    gotoTable: Vector[Short],
    reductionSymbols: Vector[Short],
    reductionSizes: Vector[Byte],
    ////-----------------
    switchBody: SwitchBody,
    classBody: Wall,
    tokenDictionary: TokenDictionary,
  ) =

    val objectPart = template"""
      object ParserBlueprint extends prosiak.runtime.Larry.Blueprint {
        override val proActionStride: Int = $actionStride
        override val proGotoStride: Int = $gotoStride
        override val proActionTable: Array[Short] = $actionTable
        override val proGotoTable: Array[Short] = $gotoTable
        override val proReductionSymbols: Array[Short] = $reductionSymbols
        override val proReductionSizes: Array[Byte] = $reductionSizes
        override val proTokenNames: Array[String] = $tokenDictionary
      }
      """

    val classPart = template"""
      final class CustomParser(_errorLog: prosiak.runtime.ErrorLog) extends prosiak.runtime.Larry(_errorLog) {
        final val proActionStride: Int = $className.ParserBlueprint.proActionStride
        final val proGotoStride: Int = $className.ParserBlueprint.proGotoStride
        final val proActionTable: Array[Short] = $className.ParserBlueprint.proActionTable
        final val proGotoTable: Array[Short] = $className.ParserBlueprint.proGotoTable
        final val proReductionSymbols: Array[Short] = $className.ParserBlueprint.proReductionSymbols
        final val proReductionSizes: Array[Byte] = $className.ParserBlueprint.proReductionSizes
        final val proTokenNames: Array[String] = $className.ParserBlueprint.proTokenNames

        //// {{ ----- User Code -----
        $classBody
        //// }} ----- User Code -----

        final override def proInvokeReductor(which: Int): Any = (which: @scala.annotation.switch) match {
          $switchBody
        }
      }
      """

    (objectPart, classPart)
