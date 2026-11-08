package prosiak.runtime


/** Abstract parser */
abstract class Parser(val proErrorLog: ErrorLog):
  /** Called by `Combine`. */
  def proReset(): Unit

  /** Callable from semantic actions. */
  def proFail(): Unit

  /** Called by the lexer. */
  def proConsumeToken(token: Token): Boolean

  /** Overridable by user. */
  protected def proOnReset(): Unit = ()

  def proGetStatus: Int
  def proGetResult: Any
  final def proIsCompleted: Boolean = proGetStatus != Parser.PENDING



object Parser:
  /** proGetStatus */
  final val PENDING = 0
  final val SUCCESS = 1
  final val FAILURE = 2
