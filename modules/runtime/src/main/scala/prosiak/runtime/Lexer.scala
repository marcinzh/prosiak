package prosiak.runtime


/** Abstract lexer */
abstract class Lexer(val proTokenQueue: TokenQueue, val proErrorLog: ErrorLog):
  /** Called by `Combine`. */
  def proReset(): Unit

  /** Called by `Combine`. */
  def proConsumeChunk(chars: String): Unit

  /** Called by `Combine`. */
  def proConsumeEof(): Unit

  /** Overridable by user. */
  def proOnReset(): Unit = ()

  /** Callable from semantic actions. */
  def proEmitToken[T](tokenId: Int, semVal: T): Unit

  /** Callable from semantic actions. */
  final def proEmitToken[T](id: Int, semVal: T, start: Long, end: Long): Unit =
    val token = proTokenQueue.push()
    token.id = id
    token.semVal = semVal
    token.start = start
    token.end = end

  /** Callable from semantic actions. */
  def proEmitExpectedError(expectedChars: String): Unit

  /** Callable from semantic actions. */
  def proEmitCustomError(message: String): Unit = proEmitError(message)
  def proEmitError(message: String): Unit
  def proEmitError(message: String, start: Long, end: Long): Unit
