package prosiak.generator.common.infra
import turbolift.!!
import prosiak.generator.SrcLoc


sealed trait LogEntry:
  def message: String
  def srcLocOpt: Option[SrcLoc] = None

  final def isError: Boolean =
    this match
      case _:Error => true
      case _ => false

  final def log: Unit !! LogFx = LogFx.log(this)


object LogEntry:
  trait Unsealed extends LogEntry

  trait WithSrcLoc extends Unsealed:
    def srcLoc: SrcLoc
    final override def srcLocOpt: Option[SrcLoc] = Some(srcLoc)
