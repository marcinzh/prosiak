package prosiak.generator.middle.felix.derivative
import turbolift.{!!, Signature, Effect, Handler}
import turbolift.bindless._
import turbolift.effects.MemoizerEffect
import prosiak.generator.middle.felix.rx.{Rx, Action}
import prosiak.generator.middle.felix.normalizer.Normalizer
import prosiak.generator.middle.felix.normalizer.NormalizerOps._


trait DeriveSig extends Signature:
  def apply(rx: Rx): Derivative !! ThisEffect


type Derive = Derive.type

case object Derive extends Effect[DeriveSig] with DeriveSig:
  override def apply(rx: Rx): Derivative !! this.type = perform(_.apply(rx))

  private case object Memo extends MemoizerEffect[Rx, Derivative]
  private type Memo = Memo.type

  val handler: ThisHandler.IdId[Normalizer & DeriveNull] =
    def compute(rx: Rx) = Memo.memo(rx)

    def compute_Impl(rx0: Rx): Derivative !! (Memo & Normalizer & DeriveNull) =
      import Rx._
      `do`:
        rx0 match
          case Epsilon | Always | Never => Derivative.uniform(Never, Footprint.empty)
          case Const(x) => Derivative.const(x)

          case Or(a, b) =>
            val Δa = compute(a).!
            val Δb = compute(b).!
            binaryOr(_ ||| _)(Δa, Δb).!

          case And(a, b) =>
            val Δa = compute(a).!
            val Δb = compute(b).!
            binaryAnd(_ &&& _)(Δa, Δb).!

          case Not(a) =>
            val Δa = compute(a).!
            unary(~_)(Δa).!

          case Arrow(a, act) =>
            val Δa = compute(a).!
            Derivative:
              Δa.partials.map: p =>
                p.rx match
                  case rx @ (Epsilon | Always) => p.copy(rx = rx, footprint = p.footprint |*| Footprint.from(act))
                  case rx => p.copy(rx = (rx :-> act).!)

          case Jux(a, b) =>
            val Δa = compute(a).!
            val Δb = compute(b).!
            val a2 = Derivative.fromNull(DeriveNull(a).!)
            val b2 = Derivative.uniform(b, Footprint.empty)
            val Δa_b = binaryJux(_ |*| _)(Δa, b2).!
            val a_Δb = binaryJux(_ |*| _)(a2, Δb).!
            binaryOr(_ ||| _)(Δa_b, a_Δb).!

          case rep @ Rep(a, _, _) =>
            val Δa = compute(a).!
            val rep2 = rep.unrollOnce.!
            unary(_ |*| rep2)(Δa).!

          case _ => sys.error("impossible")

    new impl.Proxy[Memo & Normalizer & DeriveNull] with DeriveSig:
      override def apply(rx: Rx): Derivative !! ThisEffect = compute(rx)
    .toHandler
    .partiallyProvideWith(Memo.handler(compute_Impl))


  private def unary[U](op: Rx => Rx !! U)(d: Derivative): Derivative !! U =
    `do`:
      val partials =
        for p <- d.partials yield
          p.copy(rx = op(p.rx).!)
      d.copy(partials = partials)

  private def binary[U](name: String)(footOp: (Footprint, Footprint) => Footprint)(op: (Rx, Rx) => Rx !! U)(d1: Derivative, d2: Derivative): Derivative !! U =
    `do`:
      Derivative:
        (for
          p1 <- d1.partials
          p2 <- d2.partials
          ch = p1.char & p2.char
          if ch.nonEmpty
          rx = op(p1.rx, p2.rx).!
          foot1 = if p1.rx != Rx.Never then p1.footprint else Footprint.empty
          foot2 = if p2.rx != Rx.Never then p2.footprint else Footprint.empty
          foot = footOp(foot1, foot2)
        yield ((rx, foot), ch))
        .groupMap(_._1)(_._2).toVector
        .map:
          case ((rx, foot), chs) => Partial(chs.foldUnion, rx, foot)
        .sortBy(_.char)

  private def binaryJux[U](op: (Rx, Rx) => Rx !! U)(d1: Derivative, d2: Derivative): Derivative !! U = binary("Jux")(_ |*| _)(op)(d1, d2)
  private def binaryAnd[U](op: (Rx, Rx) => Rx !! U)(d1: Derivative, d2: Derivative): Derivative !! U = binary("And")(_ &&& _)(op)(d1, d2)
  private def binaryOr[U](op: (Rx, Rx) => Rx !! U)(d1: Derivative, d2: Derivative): Derivative !! U = binary("Or")(_ ||| _)(op)(d1, d2)
