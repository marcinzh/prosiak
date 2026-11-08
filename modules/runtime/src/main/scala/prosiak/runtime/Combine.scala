package prosiak.runtime


/** Connects all the parts: lexer, parser, etc. */
abstract class Combine[T]:
  val lexer: Lexer
  val parser: Parser
  val tokenQueue: TokenQueue
  val errorLog: ErrorLog

  final def reset(): Unit =
    lexer.proReset()
    parser.proReset()
    tokenQueue.reset()
    errorLog.reset()

  final def consumeChunk(chars: String): Unit =
    try
      lexer.proConsumeChunk(chars)
    catch e =>
      parser.proFail()
      throw e

  final def consumeEof(): Unit =
    try
      lexer.proConsumeEof()
    catch e =>
      parser.proFail()
      throw e

  final def result: Either[Vector[Error], T] =
    parser.proGetStatus match
      case Parser.SUCCESS => Right(parser.proGetResult.asInstanceOf[T])
      case Parser.FAILURE => Left(errorLog.contents)
      case _ => Left(errorLog.contents :+ Error.Incomplete)

  final def parse(chars: String): Either[Vector[Error], T] =
    reset()
    lexer.proConsumeChunk(chars)
    lexer.proConsumeEof()
    result
