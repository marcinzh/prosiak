package prosiak.generator.middle.larry.grammar
import scala.collection.BitSet
import turbolift.typeclass.PlusZero


opaque type TermiSet = BitSet

object TermiSet:
  def apply(using codec: Codec)(t: Terminal): TermiSet = codec.encode1(t)
  val empty: TermiSet = BitSet()

  given PlusZero[TermiSet] with
    def zero = TermiSet.empty
    def plus(x: TermiSet, y: TermiSet): TermiSet = x | y

  extension (thiz: TermiSet)
    def unwrap: BitSet = thiz
    export unwrap.{isEmpty, nonEmpty, size}
    def decode(using Codec): Set[Terminal] = summon[Codec].decode(thiz)


  final class Codec(val allTerminals: Vector[Terminal]):
    val toIndex: Map[Terminal, Int] = allTerminals.zipWithIndex.toMap

    def encode1(termi: Terminal): TermiSet =
      BitSet(toIndex(termi))

    def encode(termis: IterableOnce[Terminal]): TermiSet =
      BitSet() ++ termis.iterator.map(toIndex)

    def decode(termis: TermiSet): Set[Terminal] =
      Set.empty[Terminal] ++ termis.iterator.map(allTerminals)
