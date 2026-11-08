package prosiak.generator.middle.felix.derivative
import turbolift.{!!, Signature, Effect, Handler}
import turbolift.bindless._
import turbolift.effects.MemoizerEffect
import prosiak.generator.middle.felix.rx.Rx


trait DeriveNullSig extends Signature:
  def apply(rx: Rx): DerivativeNull !! ThisEffect


type DeriveNull = DeriveNull.type

case object DeriveNull extends Effect[DeriveNullSig] with DeriveNullSig:
  override def apply(rx: Rx): DerivativeNull !! this.type = perform(_.apply(rx))

  val handler: ThisHandler.IdId[Any] =
    case object Memo extends MemoizerEffect[Rx, DerivativeNull]
    type Memo = Memo.type

    def compute(rx: Rx) = Memo.memo(rx)

    def compute_Impl(rx: Rx): DerivativeNull !! Memo =
      import Rx._
      `do`:
        rx match
          case Epsilon | Always => DerivativeNull.some
          case Const(_) | Never => DerivativeNull.none
          case Jux(a, b) => compute(a).! |*| compute(b).!
          case And(a, b) => compute(a).! &&& compute(b).!
          case Or(a, b) => compute(a).! ||| compute(b).!
          case Not(a) => compute(a).!.not
          case Arrow(a, x) =>
            compute(a).!.unwrap match
              case Some(y) => DerivativeNull(Some(y |*| Footprint.from(x)))
              case None => DerivativeNull.none
          case Rep(a, b, t) => 
            if t.hasZero then
              DerivativeNull.some
            else
              val Δa = compute(a).!
              val Δb = compute(b).!
              (Δa :: List.fill(t.min - 1)(List(Δb, Δa)).flatten).reduce(_ |*| _)

    new impl.Proxy[Memo] with DeriveNullSig:
      override def apply(rx: Rx): DerivativeNull !! ThisEffect = compute(rx)
    .toHandler
    .provideWith(Memo.handler(compute_Impl))
