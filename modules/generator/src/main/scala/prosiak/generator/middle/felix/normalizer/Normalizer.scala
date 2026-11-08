package prosiak.generator.middle.felix.normalizer
import turbolift.{!!, Signature, Effect, Handler}
import turbolift.bindless._
import turbolift.effects.StateEffect
import prosiak.generator.middle.felix.rx.Rx


trait NormalizerSig extends Signature:
  def cache(rx: Rx): Rx !! ThisEffect


type Normalizer = Normalizer.type

case object Normalizer extends Effect[NormalizerSig] with NormalizerSig:
  override def cache(rx: Rx): Rx !! this.type = perform(_.cache(rx))

  val handler: ThisHandler.IdId[Any] =
    case object Cache extends StateEffect[Map[Rx, Rx]]
    type Cache = Cache.type

    new impl.Proxy[Cache] with NormalizerSig:
      override def cache(a: Rx): Rx !! ThisEffect =
        Cache.getsEff: m =>
          `do`:
            m.get(a) match
              case Some(b) => b
              case None =>
                Cache.put(m.updated(a, a)).!
                a
    .toHandler
    .provideWith(Cache.handlers.local(Map()).dropState)
