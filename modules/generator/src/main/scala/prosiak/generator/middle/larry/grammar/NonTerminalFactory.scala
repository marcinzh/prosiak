package prosiak.generator.middle.larry.grammar
import turbolift.{!!, Effect, Signature, Handler}
import turbolift.Extensions._
import turbolift.bindless._
import turbolift.effects.{ReaderEffect, StateEffect}
import prosiak.generator.common.MiscExtensions._


trait NonTerminalFactorySignature extends Signature:
  //// The only valid use case of `fresh` and `clonee` is inside `body` parameter of `withClonee`
  def withClonee[A, U <: ThisEffect](nont: NonTerminal)(body: A !! U): A !! U

  //// Clonee is the `NonTerminal.Original` currently designated for cloning
  def clonee: NonTerminal !! ThisEffect

  //// Create fresh clone
  def fresh: NonTerminal !! ThisEffect


type NonTerminalFactory = NonTerminalFactory.type

case object NonTerminalFactory extends Effect[NonTerminalFactorySignature] with NonTerminalFactorySignature:
  override def withClonee[A, U <: this.type](nont: NonTerminal)(body: A !! U): A !! U = perform(_.withClonee(nont)(body))
  override def clonee: NonTerminal !! this.type = perform(_.clonee)
  override def fresh: NonTerminal !! this.type = perform(_.fresh)

  def handler(originals: Vector[NonTerminal]): Handler[Identity, (_, Vector[NonTerminal]), this.type, Any] =
    case object R extends ReaderEffect[Option[NonTerminal]]
    case object S extends StateEffect[FactoryState]

    new impl.Proxy[R.type & S.type] with NonTerminalFactorySignature:
      override def withClonee[A, U <: ThisEffect](nont: NonTerminal)(body: A !! U): A !! U =
        R.localPut(Some(nont))(body)

      override def clonee: NonTerminal !! ThisEffect = R.asks(_.get)

      override def fresh: NonTerminal !! ThisEffect =
        `do`:
          val x = clonee.!
          S.update(_.fresh(x)).!

    .toHandler
    .provideWith:
      S.handler(FactoryState.initial(originals)).mapState(_.collect) &&&!
      R.handler(None)


  private final case class FactoryState private (
    originals: Vector[NonTerminal],
    cloneHistory: Map[NonTerminal, Vector[NonTerminal]],
  ):
    def fresh(clonee: NonTerminal): (NonTerminal, FactoryState) =
      val original: NonTerminal.Original = clonee.toOriginal
      val oldClones = this.cloneHistory(original)
      val newClone = NonTerminal.Cloned(original, oldClones.size)
      val newCloneHistory = this.cloneHistory.updated(original, oldClones :+ newClone)
      (newClone, copy(cloneHistory = newCloneHistory))

    def collect: Vector[NonTerminal] =
      originals.flatMap(p => Iterator(p) ++ cloneHistory(p))


  private object FactoryState:
    def initial(originals: Vector[NonTerminal]): FactoryState =
      val history = originals.iterator.map((_, Vector())).toMapSafe
      FactoryState(originals, history)
