package prosiak.generator.middle.larry.vmachine
import prosiak.generator.frontend.typ.Type


final case class Selector(depth: Int, indices: Vector[Int], types: Vector[Type]):
  require(indices.forall(_ < depth))
  require(depth == types.size)
  def arity = indices.size
  override def toString: String =
    (0 until depth).map(x => s"${if indices.contains(x) then x.toString else "_"}:${types(x)}")
    .mkString("[", ", ", "]")
