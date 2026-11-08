package prosiak.generator.backend.common.numeric


object Syntax:
  extension (thiz: Vector[Int])
    def toBytes(name: String): Vector[Byte] =
      checkRange(-0x80 to 0x7f, name, thiz)
      thiz.map(_.toByte)

    def toShorts(name: String): Vector[Short] =
      checkRange(-0x8000 to 0x7fff, name, thiz)
      thiz.map(_.toShort)

  private def checkRange(r: Range, name: String, xs: Vector[Int]) =
    xs.zipWithIndex.foreach: (x, i) =>
      if !r.contains(x) then
        sys.error(s"Hard coded limit exceeded: $name at index $i, value $x ∉ [${r.start}..${r.end}]")
