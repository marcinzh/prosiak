package prosiak.generator.middle.felix.normalizer
import turbolift.!!
import turbolift.bindless._
import turbolift.Extensions._
import prosiak.generator.frontend.ast.expr.Times
import prosiak.generator.common.data.character.FuzzyChar
import prosiak.generator.middle.felix.rx.{Rx, Action}
import prosiak.generator.middle.felix.vmachine.DataInstruction
import Rx._


object NormalizerOps:
  val ε : Rx = Epsilon

  def const(ch: FuzzyChar): Rx !! Normalizer = 
    `do`:
      ch match
        case FuzzyChar.Empty => Never
        case _ => Const(ch).id.!


  extension (thiz: Rx)
    def id: Rx !! Normalizer = Normalizer.cache(thiz)

    def |*|(that: Rx): Rx !! Normalizer =
      `do`:
        (thiz, that) match
          case (Never, _)             => Never
          case (_, Never)             => Never
          case (Epsilon | Always, x)  => x
          case (x, Epsilon | Always)  => x
          case (a, Jux(b, c))         => ((a |*| b).! |*| c).!
          case _                      => Jux(thiz, that).id.!

    def &&&(that: Rx): Rx !! Normalizer = 
      `do`:
        (thiz, that) match
          case (Never, _)  => Never
          case (_, Never)  => Never
          case (Always, x) => x
          case (x, Always) => x
          case _           => Refold.and(thiz, that).!

    def |||(that: Rx): Rx !! Normalizer =
      `do`:
        (thiz, that) match
          case (Never, x)  => x
          case (x, Never)  => x
          case (Always, _) => Always
          case (_, Always) => Always
          case _           => Refold.or(thiz, that).!

    def :->(action: Action): Rx !! Normalizer = 
      `do`:
        thiz match
          case Never => Never
          case _     => Arrow(thiz, action).id.!

    def unary_~ : Rx !! Normalizer = 
      `do`:
        thiz match
          case Always   => Never
          case Never    => Always
          case Const(x) => const(FuzzyChar.FullWithEof ~ x).!
          case Not(x)   => x
          case _        => Not(thiz).id.!

    def |^|(times: Times): Rx !! Normalizer =
      (thiz, Epsilon) |^| times


  extension (thiz: Rx.Rep)
    def unrollOnce: Rx !! Normalizer =
      `do`:
        //// `s` becomes `ε` after first expansion
        val Rep(a, s, t) = thiz
        ((s |*| a).! |^| t.decrease).!


  extension (thiz: (Rx, Rx))
    def |^|(times: Times): Rx !! Normalizer =
      `do`:
        times match
          case Times.Exactly(0) => Epsilon
          case Times.Exactly(1) => thiz._1
          case _ => thiz match
            case (Never, _) => Never
            case (_, Never) => Never
            case (Epsilon, Epsilon) => Epsilon
            case (a, b) => Rep(a, b, times).id.!


  extension (thiz: Vector[Rx])
    def foldOr: Rx !! Normalizer = foldStuff(Never, _ ||| _)
    def foldAnd: Rx !! Normalizer = foldStuff(Always, _ &&& _)
    def foldJux: Rx !! Normalizer = foldStuff(Epsilon, _ |*| _)

    private def foldStuff(zero: Rx, op: (Rx, Rx) => Rx !! Normalizer): Rx !! Normalizer =
      `do`:
        thiz match
          case Vector() => zero
          case Vector(a) => a
          case as => as.reduceLeftEff(op).!
