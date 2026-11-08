package prosiak.generator.middle.felix.normalizer
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.Rx
import NormalizerOps._
import Rx._


private object Refold:
  val and: Refold = new RefoldImpl with RefoldOps.And
  val or: Refold = new RefoldImpl with RefoldOps.Or


private trait Refold:
  def apply(lhs: Rx, rhs: Rx): Rx !! Normalizer


private trait RefoldImpl extends Refold with RefoldOps:
  object Ctor:
    def apply(a: Rx, b: Rx): Rx !! Normalizer = ctor(a, b).id
    def unapply(x: Rx) = dtor(x)


  override def apply(a: Rx, b: Rx): Rx !! Normalizer =
    `do`:
      val (as, ma) = split(a)
      val (bs, mb) = split(b)
      val cs = (ma, mb) match
        case (Some(ha), Some(hb)) => Vector(const(ha | hb).!)
        case (Some(ha), None) => Vector(const(ha).!)
        case (None, Some(hb)) => Vector(const(hb).!)
        case (None, None) => Vector()
      val ds = ((as ++ bs).distinct ++ cs).sorted
      fold(ds).!


  private final def split(a: Rx): (Vector[Rx], Option[FuzzyChar]) =
    val as = unfold(a)
    as.collectFirst { case Const(x) => x } match
      case None => (as, None)
      case some =>
        val as2 = as.filter { case Const(_) => false; case _ => true }
        (as2, some)


  private final def unfold(a: Rx): Vector[Rx] =
    a match
      case Ctor(b, c) => unfold(b) ++ unfold(c)
      case _ => Vector(a)


  private final def fold(as: Vector[Rx]): Rx !! Normalizer =
    `do`:
      as match
        case Vector() => sys.error("impossible")
        case Vector(a) => a
        case _ => fold1(as.init, as.last).!


  private final def fold1(as: Vector[Rx], b: Rx): Rx !! Normalizer =
    `do`:
      if as.isEmpty then
        b
      else
        val c = Ctor(as.last, b).!
        fold1(as.init, c).!
