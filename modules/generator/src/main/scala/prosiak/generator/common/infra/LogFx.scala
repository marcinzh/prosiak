package prosiak.generator.common.infra
import turbolift.{!!, Signature, Effect, Handler}
import turbolift.bindless._
import turbolift.Extensions._
import turbolift.effects.{WriterEffectK, ErrorEffectK}
import prosiak.generator.{LogEntry => LogEntry2, Result}


trait LogSig extends Signature:
  def log(logEntry: LogEntry): Unit !! ThisEffect
  def barrier: Unit !! ThisEffect

type LogFx = LogFx.type

case object LogFx extends Effect[LogSig] with LogSig:
  final override def log(logEntry: LogEntry): Unit !! this.type = perform(_.log(logEntry))
  final override def barrier: Unit !! this.type = perform(_.barrier)

  private final def die: Nothing !! this.type = barrier.flatMap(_ => ???)

  final def oneError(e: Error): Nothing !! this.type =
    e.log &&! die

  final def manyErrors(es: Vector[Error]): Nothing !! this.type =
    es.foreachEff(_.log) &&! die


  def rawHandler: ThisHandler[Identity, [X] =>> (Option[X], Vector[LogEntry]), Any] =
    new impl.Stateful[Identity, [X] =>> (Option[X], Vector[LogEntry]), Any] with impl.Parallel.ForkJoin with LogSig:
      override type Local = Vector[LogEntry]
      override def onInitial = !!.pure(Vector())
      override def onReturn(a: Unknown, l: Local) = !!.pure((Some(a), l))
      override def onOnce(aaa: (Option[Unknown], Vector[LogEntry])) = aaa._1

      override def onRestart(aaa: (Option[Unknown], Vector[LogEntry])) =
        `do`:
          val (aa, l) = aaa
          Local.modify(_ ++ l).!
          aa match
            case Some(a) => a
            case None => doAbort.!

      override def onZip[A, B, C](aaa: (Option[A], Vector[LogEntry]), bbb: (Option[B], Vector[LogEntry]), k: (A, B) => C): (Option[C], Vector[LogEntry]) =
        val (aa, l1) = aaa
        val (bb, l2) = bbb
        val c =
          aa match
            case Some(a) => bb match
              case Some(b) => Some(k(a, b))
              case _ => None
            case _ => None
        (c, l1 ++ l2)

      override def onFork(l: Local): (Local, Local) = (l, Vector())

      override def log(logEntry: LogEntry): Unit !! ThisEffect =
        Local.modify(_ :+ logEntry)

      override def barrier: Unit !! ThisEffect =
        `do`:
          if Local.get.!.exists(_.isError) then
            doAbort.!

      def doAbort: Nothing !! Ambient =
        Local.get.flatMap(Control.abort(None, _))

    .toHandler


  def validationHandler: ThisHandler[Identity, Const[(Vector[Error], Vector[Warning])], Any] =
    rawHandler.mapK([X] => (result: (Option[X], Vector[LogEntry])) => {
      val es = result._2.collect { case e: Error => e }
      val ws = result._2.collect { case w: Warning => w }
      (es, ws)
    })

  def optionHandler: ThisHandler[Identity, [X] =>> (Option[X], Vector[LogEntry2]), Any] =
    rawHandler.mapK([X] => (result: (Option[X], Vector[LogEntry])) => {
      val xs = result._2.map:
        case e: Error => LogEntry2(LogEntry2.Kind.Error, e.message, e.srcLocOpt)
        case w: Warning => LogEntry2(LogEntry2.Kind.Warning, w.message, w.srcLocOpt)
        case _ => sys.error("impossible")
      (result._1, xs)
    })

  def mainHandler: ThisHandler[Const[String], Const[Result], Any] =
    optionHandler.project[String].mapK([X] => (result: (Option[String], Vector[LogEntry2])) => {
      Result(result._1, result._2)
  })

  def testHandler: ThisHandler[Identity, Identity, Any] =
    optionHandler.mapK([X] => (result: (Option[X], Vector[LogEntry2])) => {
      // debug
      if false then
        Result(Some(""), result._2).printLog(false)
      result._1.get 
  })
