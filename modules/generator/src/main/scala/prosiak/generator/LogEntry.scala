package prosiak.generator


/** Either error or warning.
  *
  * Comes as a part of [[Result]].
  */
final case class LogEntry(
  kind: LogEntry.Kind,
  message: String,
  srcLocOpt: Option[SrcLoc],
):
  def isError: Boolean = kind == LogEntry.Kind.Error


object LogEntry:
  enum Kind:
    case Error
    case Warning
