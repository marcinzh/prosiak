package prosiak.makro
import scala.quoted.*
import prosiak.generator.{Generator, LogEntry}
import prosiak.runtime.Combine


private object MacroImpl:
  def impl(scExpr: Expr[StringContext], argsExpr: Expr[Seq[Any]])(using Quotes): Expr[Combine[?]] =
    import quotes.reflect.*

    val dslSource: String =
      val parts: Vector[String] = scExpr match
        case '{ StringContext(${ Varargs(partExprs) }*) } => partExprs.map(_.valueOrAbort).toVector
        case _ => report.errorAndAbort("impossible")

      val argTerms: Vector[Term] = argsExpr match
        case Varargs(exprs) => exprs.map(_.asTerm).toVector
        case _ => Vector()

      val renderedArgs: Vector[String] = renderArgs(argTerms)

      val sb = new StringBuilder(parts.head)
      for (part, arg) <- parts.tail.zip(renderedArgs) do
        sb.append(arg).append(part)
      sb.result()

    // println("---------------------")
    // println(s"$dslSource")
    // println("---------------------")

    val result = Generator.run(dslSource)

    for entry <- result.log do
      val message = s"[prosiak] ${entry.message}"
      val pos =
        val base = scExpr.asTerm.pos
        entry.srcLocOpt match
          case None => base
          case Some(srcLoc) => Position(base.sourceFile, base.start + srcLoc.start, base.start + srcLoc.end)
      entry.kind match
        case LogEntry.Kind.Warning => report.warning(message, pos)
        case LogEntry.Kind.Error => report.error(message, pos)

    result.dropLog match
      case None => report.errorAndAbort(s"${result.errorCount} errors in DSL occured", scExpr)

      case Some(scalaSource) =>
        // report.info(s"Prosiak grammar parsed successfully")
        val fullSource = scalaSource + "\n\nnew Prosiak()\n"
        // println("---------------------")
        // println(fullSource)
        // println("---------------------")
        val block: Term = ScalaParser.parseAsBlock(fullSource)
        val block2 = fixCtorParams(fixTypes(block))
        block2.asExpr.asInstanceOf[Expr[Combine[?]]]


  //// Embeds Scala snippets in DSL source
  private def renderArgs(using quotes: Quotes)(argTerms: Vector[quotes.reflect.Term]): Vector[String] =
    import quotes.reflect.*

    val typMarkers: Set[Symbol] = Set(
      Symbol.requiredMethod("prosiak.makro.Syntax.typ"),
      Symbol.requiredMethod("prosiak.makro.Syntax.T"),
      Symbol.requiredMethod("scala.Predef.classOf"),
    )

    def embed(x: String): String = "${" + x + "}"

    for t <- argTerms yield
      t.underlyingArgument match
        case TypeApply(fun, List(targ)) if typMarkers(fun.symbol) => embed(targ.tpe.show)
        case Literal(ClassOfConstant(tpe)) => embed(tpe.show)
        case lam @ Lambda(params, _) =>
          val applied = params.indices.map(i => s"%$i").mkString(", ")
          embed(s"(${lam.show}).apply($applied)")
        case other => embed(other.show)


  //// Fixes ScalaParser's output
  private def fixTypes(using quotes: Quotes)(blockTerm: quotes.reflect.Term): quotes.reflect.Term =
    import quotes.reflect.*

    def definedInExpansion(sym: Symbol): Boolean =
      Iterator.iterate(sym)(_.maybeOwner)
        .takeWhile(!_.isNoSymbol)
        .contains(Symbol.spliceOwner)

    new TreeMap:
      override def transformTypeTree(t: TypeTree)(o: Symbol): TypeTree =
        t match
          case id: TypeIdent if definedInExpansion(id.symbol) => Inferred(id.tpe)
          case _ => super.transformTypeTree(t)(o)
    .transformTerm(blockTerm)(Symbol.spliceOwner)


  //// Fixes ScalaParser's output
  private def fixCtorParams(using quotes: Quotes)(blockTerm: quotes.reflect.Term): quotes.reflect.Term =
    import quotes.reflect.*

    def toCtorParam(cd: ClassDef): TreeMap =
      new TreeMap:
        override def transformTerm(t: Term)(o: Symbol): Term = t match
          case id: Ident if id.symbol.flags.is(Flags.ParamAccessor) && id.symbol.owner == cd.symbol =>
            Select(This(cd.symbol), id.symbol)
          case _ => super.transformTerm(t)(o)

    new TreeMap:
      override def transformStatement(s: Statement)(o: Symbol): Statement = s match
        case cd: ClassDef =>
          val tmap = toCtorParam(cd)
          val parents2 = cd.parents.map:
            case t: Term => tmap.transformTerm(t)(cd.symbol)
            case other   => other
          ClassDef.copy(cd)(
            name = cd.name,
            constr = cd.constructor,
            parents = parents2,
            selfOpt = cd.self,
            body = cd.body.map(transformStatement(_)(cd.symbol))
          )
        case _ => super.transformStatement(s)(o)
    .transformTerm(blockTerm)(Symbol.spliceOwner)
