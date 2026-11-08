package prosiak.generator.middle.felix.vmachine
import turbolift.{!!, Effect, Signature, Handler}
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{WriterEffectK, StateEffect}
import prosiak.generator.frontend.typ.Type


trait RegisterFactorySignature extends Signature:
  def freshGeneral(typ: Type): Register.General !! ThisEffect
  def freshLookaheadMarker: Register.LookaheadMarker !! ThisEffect
  def freshSliceMarker: Register.SliceMarker !! ThisEffect
  def freshListAccumulator(typ: Type): Register.ListAccumulator !! ThisEffect
  def freshOptionAccumulator(typ: Type): Register.OptionAccumulator !! ThisEffect


type RegisterFactory = RegisterFactory.type

case object RegisterFactory extends Effect[RegisterFactorySignature] with RegisterFactorySignature:
  override def freshGeneral(typ: Type): Register.General !! this.type = perform(_.freshGeneral(typ))
  override def freshLookaheadMarker: Register.LookaheadMarker !! this.type = perform(_.freshLookaheadMarker)
  override def freshSliceMarker: Register.SliceMarker !! this.type = perform(_.freshSliceMarker)
  override def freshListAccumulator(typ: Type): Register.ListAccumulator !! this.type = perform(_.freshListAccumulator(typ))
  override def freshOptionAccumulator(typ: Type): Register.OptionAccumulator !! this.type = perform(_.freshOptionAccumulator(typ))

  def handler: Handler[Identity, (_, Vector[Register]), this.type, Any] =
    case object S extends StateEffect[Counters]
    case object W extends WriterEffectK[Vector, Register]

    final case class Counters(
      global: Int,
      general: Int,
      backtrack: Int,
      slice: Int,
      list: Int,
      option: Int,
    )

    new impl.Proxy[S.type & W.type] with RegisterFactorySignature:
      override def freshGeneral(typ: Type) = fresh(Register.Kind.General, Register.General(_, _, typ))
      override def freshLookaheadMarker = fresh(Register.Kind.LookaheadMarker, Register.LookaheadMarker(_, _))
      override def freshSliceMarker = fresh(Register.Kind.SliceMarker, Register.SliceMarker(_, _))
      override def freshListAccumulator(typ: Type) = fresh(Register.Kind.ListAccumulator, Register.ListAccumulator(_, _, typ))
      override def freshOptionAccumulator(typ: Type) = fresh(Register.Kind.OptionAccumulator, Register.OptionAccumulator(_, _, typ))

      private def fresh[R <: Register](k: Register.Kind, ctor: (Int, Int) => R) =
        `do`:
          val s = S.get.!
          val i = k match
            case Register.Kind.General =>
              S.put(s.copy(global = s.global + 1, general = s.general + 1)).!
              s.general
            case Register.Kind.LookaheadMarker =>
              S.put(s.copy(global = s.global + 1, backtrack = s.backtrack + 1)).!
              s.backtrack
            case Register.Kind.SliceMarker =>
              S.put(s.copy(global = s.global + 1, slice = s.slice + 1)).!
              s.slice
            case Register.Kind.ListAccumulator =>
              S.put(s.copy(global = s.global + 1, list = s.list + 1)).!
              s.list
            case Register.Kind.OptionAccumulator =>
              S.put(s.copy(global = s.global + 1, option = s.option + 1)).!
              s.option
          val register = ctor(s.global, i)
          W.tell(register).!
          register

    .toHandler
    .provideWith:
      S.handler(Counters(0, 0, 0, 0, 0, 0)).dropState &&&!
      W.handler
    