package prosiak.generator.middle.felix.derivative
import prosiak.generator.middle.felix.rx.Rx
import prosiak.generator.common.data.character.FuzzyChar


final case class Partial(char: FuzzyChar, rx: Rx, footprint: Footprint):
  override def toString = s"($char ==> $rx ; $footprint)"


object Partial:
  def uniform(rx: Rx, footprint: Footprint): Partial = Partial(FuzzyChar.FullWithEof, rx, footprint)
