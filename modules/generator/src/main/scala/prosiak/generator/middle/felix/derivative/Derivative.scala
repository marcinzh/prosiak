package prosiak.generator.middle.felix.derivative
import turbolift.typeclass.PlusZero
import turbolift.Extensions._
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.Rx


final case class Derivative(partials: Vector[Partial]):
  require(partials.forall(_.char.nonEmpty))
  require(partials.map(_.char).distinct.size == partials.size)
  require(partials.size <= 1 || partials.map(_.char).foldIntersection == FuzzyChar.Empty)

  def nonEmptyPartials: Vector[Partial] = partials.filter(_.rx != Rx.Never)

  def expectedChar: FuzzyChar = nonEmptyPartials.map(_.char).foldPlus

  override def toString: String = partials.mkString("; ") 

  def toMultilineString(indent: String): String = 
    if partials.size <= 1 then
      toString 
    else
      partials.mkString(s"\n$indent", s"\n$indent", "\n") 


object Derivative:
  def uniform(rx: Rx, footprint: Footprint): Derivative = Derivative(Vector(Partial.uniform(rx, footprint)))

  def fromNull(dn: DerivativeNull): Derivative =
    dn.unwrap match
      case None => uniform(Rx.Never, Footprint.empty)
      case Some(footprint) => uniform(Rx.Epsilon, footprint)

  def const(ch: FuzzyChar): Derivative =
    val partials =
      Vector(
        Partial(ch, Rx.Epsilon, Footprint.empty),
        Partial(FuzzyChar.FullWithEof ~ ch, Rx.Never, Footprint.empty),
      )
      .filter(_.char.nonEmpty)
      .sortBy(_.char)
    Derivative(partials)
