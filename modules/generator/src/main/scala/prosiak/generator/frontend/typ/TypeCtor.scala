package prosiak.generator.frontend.typ
import Type.{Void, Top, Bottom}


object TypeCtor:
  def option(t: Type): Type = unaryCtor(t)(Type.Option(_))

  def list(t: Type): Type = unaryCtor(t)(Type.List(_))

  private def unaryCtor(typ: Type)(f: Type => Type): Type =
    typ match
      case Void => Void
      case Bottom => Bottom
      case _ => f(typ)

  def tuple(types: Vector[Type]): Type =
    types.filter(_ != Void) match
      case Vector() => Void
      case Vector(t) => t
      case ts => if ts.contains(Bottom) then Bottom else Type.Tuple(ts)

  def allSameOrElseTop(types: Vector[Type]): Type =
    types.filter(_ != Bottom).distinct match
      case Vector() => Bottom
      case Vector(t) => t
      case ts => Top
