package prosiak.generator.middle.felix.derivative
import turbolift.typeclass.PlusZero
import turbolift.typeclass.Syntax._
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.Action


final class Footprint(
  val orderOfOccurence: Int,
  val transform: Action.Transform,
  val acceptOpt: Option[Action.Accept]
):
  override def toString: String =
    if this == Footprint.empty then
      "ℕ𝕆ℙ"
    else
      val a = { val x = transform.toString; if x.isEmpty then Nil else List(x) }
      val b = acceptOpt.map(x => List(x.toString)).getOrElse(Nil)
      val e = (a ++ b).mkString(" ")
      s"@$orderOfOccurence $e"

  def |*|(that: Footprint): Footprint =
    def transf = transform |*| that.transform
    acceptOpt match
      case None => Footprint(that.orderOfOccurence, transf, that.acceptOpt)
      case _ => sys.error(s"impossible: $this |*| $that")

  def &&&(that: Footprint): Footprint =
    def transf = transform |*| that.transform
    (acceptOpt, that.acceptOpt) match
      case (None, None) => Footprint(that.orderOfOccurence, transf, None)
      case _ => sys.error(s"impossible: $this &&& $that")

  def |||(that: Footprint): Footprint =
    def transf = transform |*| that.transform
    (acceptOpt, that.acceptOpt) match
      case (Some(_), Some(_)) => if orderOfOccurence <= that.orderOfOccurence then this else that
      case (x, None) => Footprint(this.orderOfOccurence, transf, x)
      case (None, x) => Footprint(that.orderOfOccurence, transf, x)


object Footprint:
  val empty = Footprint(Int.MaxValue, Transform.empty, None)

  def from(action: Action): Footprint =
    action.unordered match
      case trans: Action.Transform => Footprint(action.orderOfOccurence, trans, None)
      case accept: Action.Accept => Footprint(action.orderOfOccurence, Transform.empty, Some(accept))

  export prosiak.generator.middle.felix.rx.Action.{Jump, Transform, Accept}
