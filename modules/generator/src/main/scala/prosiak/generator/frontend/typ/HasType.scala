package prosiak.generator.frontend.typ


trait HasType:
  val typ: Type


trait HasCopyWithType[This <: HasCopyWithType[This]] extends HasType:
  this: This =>
  final def copyWithType(t: Type): This = if typ == t then this else doCopyWithType(t)
  protected def doCopyWithType(t: Type): This
