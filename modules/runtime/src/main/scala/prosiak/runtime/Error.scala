package prosiak.runtime


sealed trait Error:
  def start: Long
  def end: Long
  def message: String
  final override def toString: String = String.format("[%d:%d] %s", start, end, message)


object Error:
  final case class UnexpectedToken(
    override val start: Long,
    override val end: Long,
    tokenName: String,
  ) extends Error:
    override def message: String = s"Unexpected token: $tokenName"

  final case class ExpectedChars(
    override val start: Long,
    override val end: Long,
    expectedChars: String,
    actualChar: String,
  ) extends Error:
    override def message: String = s"Expected characters: $expectedChars, actual: $actualChar"

  case object Incomplete extends Error:
    override val start: Long = 0
    override val end: Long = 0
    override def message: String = "Incomplete"

  final case class Custom(
    override val start: Long,
    override val end: Long,
    override val message: String,
  ) extends Error
