package prosiak.generator.middle.felix.derivative


final case class DerivativeNull(unwrap: Option[Footprint]):
  def |*|(that: DerivativeNull): DerivativeNull =
    (this.unwrap, that.unwrap) match
      case (Some(a), Some(b)) => DerivativeNull(Some(a |*| b))
      case _ => DerivativeNull.none

  def &&&(that: DerivativeNull): DerivativeNull =
    (this.unwrap, that.unwrap) match
      case (Some(a), Some(b)) => DerivativeNull(Some(a &&& b))
      case _ => DerivativeNull.none

  def |||(that: DerivativeNull): DerivativeNull =
    (this.unwrap, that.unwrap) match
      case (Some(a), Some(b)) => DerivativeNull(Some(a ||| b))
      case (None, _) => that
      case (_, None) => this

  def not : DerivativeNull =
    this.unwrap match
      case None => DerivativeNull.some
      case _ => DerivativeNull.none


object DerivativeNull:
  val some: DerivativeNull = DerivativeNull(Some(Footprint.empty))
  val none: DerivativeNull = DerivativeNull(None)
