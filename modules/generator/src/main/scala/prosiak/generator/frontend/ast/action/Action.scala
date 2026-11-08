package prosiak.generator.frontend.ast.action


final case class Action(frags: Vector[ActionFrag], lookaheadSize: Int):
  override def toString = frags.mkString(", ")

  def getCodes: Vector[Code] = frags.flatMap(_.getCode)
  def getTransformers: Vector[Transformer] = frags.collect { case ActionFrag.JustTransformer(t) => t }
  def getMutators: Vector[Mutator] = frags.collect { case ActionFrag.JustMutator(m) => m }
  def getEmitters: Vector[Emitter] = frags.collect { case ActionFrag.JustEmitter(e) => e }
  def getJumps: Vector[Jump] = frags.collect { case ActionFrag.JustJump(j) => j }
  def usedArgs: Set[Int] = getCodes.map(_.usedArgs).foldLeft(Set[Int]())(_ | _)
  def modCode(f: Code => Code): Action = copy(frags = frags.map(_.modCode(f)))
  def modArgs(f: Int => Int): Action = modCode(_.modArgs(f))
  def hasAccepts: Boolean =
    frags.exists:
      case
        ActionFrag.JustMutator(_) |
        ActionFrag.JustEmitter(_) |
        ActionFrag.JustJump(_) => true
      case _ => false


object Action:
  def apply(frag: ActionFrag): Action = Action(Vector(frag), 0)
  def apply(tr: Transformer): Action = Action(ActionFrag.JustTransformer(tr))
  def apply(mut: Mutator): Action = Action(ActionFrag.JustMutator(mut))
  def apply(em: Emitter): Action = Action(ActionFrag.JustEmitter(em))

  object HasEmits:
    def unapply(a: Action): Option[Vector[Emitter]] =
      onlyIfNonEmpty(a.getEmitters)

  object HasHashtagEmits:
    def unapply(a: Action): Option[Vector[String]] =
      onlyIfNonEmpty(a.getEmitters.collect { case x: Emitter.Hashtag => x.name })

  object HasKeywordEmits:
    def unapply(a: Action): Option[Vector[String]] =
      onlyIfNonEmpty(a.getEmitters.collect { case x: Emitter.Keyword => x.text })

  private def onlyIfNonEmpty[T](xs: Vector[T]) = if xs.isEmpty then None else Some(xs)
