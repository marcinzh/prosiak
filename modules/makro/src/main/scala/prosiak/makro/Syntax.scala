package prosiak.makro
import scala.quoted.*
import prosiak.runtime.Combine


object Syntax:
  def typ[T]: Any = sys.error("Intentionally left unimplemented")
  def T[X]: Any = typ[X]

  extension (inline sc: StringContext)
    transparent inline def _prosiak(inline args: Any*): Combine[?] =
      ${ MacroImpl.impl('{sc}, '{args}) }

