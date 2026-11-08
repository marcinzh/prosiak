package prosiak.runtime


abstract class Felix(_tokenQueue: TokenQueue, _errorLog: ErrorLog) extends Lexer(_tokenQueue, _errorLog) with Felix.Blueprint:
  protected var proState: Short = 0  //// -1 when `%halt`
  protected var proCharClass: Short = 0

  private var theChunk: String = ""
  private var theTokenStart: Int = 0
  private var theTokenEnd: Int = 0
  private var theTokenCut: Int = 0
  private var theChunkOffset: Long  = 0
  private var theStackSize: Int = 0
  private var theStack: Array[Short] = new Array(Felix.initialStackSize)

  //---------- abstract Lexer's overrides ----------

  final override def proReset(): Unit =
    this.theChunk = ""
    this.theTokenStart = 0
    this.theTokenEnd = 0
    this.theTokenCut = 0
    this.proState = 0
    this.proCharClass = 0
    this.theChunkOffset = 0
    this.theStackSize = 0
    if theStack == null || theStack.size != Felix.initialStackSize then
      this.theStack = new Array(Felix.initialStackSize)
    proOnReset()


  final override def proConsumeChunk(chars: String): Unit =
    if !chars.isEmpty() then
      if theChunk.isEmpty then
        theChunk = chars
      else
        theChunk += chars
      doConsumeChars()
      proTokenQueue.drain()


  final override def proConsumeEof(): Unit =
    this.proCharClass = 0
    this.theChunk += '\u0000'
    proInnerLoop()
    proEmitToken(0, "%eof")
    proTokenQueue.drain()

  //---------- The main loop ----------

  private final def doConsumeChars(): Unit =
    val n = theChunk.size
    while theTokenEnd < n && proState >= 0 do
      val ch = theChunk.charAt(theTokenEnd)
      this.proCharClass = classifyChar(ch)
      proInnerLoop()
    end while

    if theTokenStart == n then
      this.theChunkOffset += n
      this.theChunk = ""
      this.theTokenEnd = 0
      this.theTokenStart = 0
      this.theTokenCut = 0
    else
      //// Keep leftovers of the chunk after backtracking
      val i = theTokenStart
      this.theChunkOffset += i
      this.theChunk = theChunk.substring(i)
      this.theTokenEnd -= i
      this.theTokenCut -= i
      this.theTokenStart = 0

  // Overridden in generated subclass
  protected def proInnerLoop(): Unit

  private final def classifyChar(ch: Char): Short =
    if ch <= 0xff then 
      proFastCharClass(ch)
    else
      var lo = 0
      var hi = proSlowCharClassBST.size - 1
      var result = -1
      while lo <= hi do
        val mid = (lo + hi) >>> 1
        if proSlowCharClassBST(mid) <= ch then
          result = mid
          lo = mid + 1
        else
          hi = mid - 1
      proSlowCharClassLUT(result)

  private final def peekNextChar(): String =
    if theTokenEnd < theChunk.size then
      "'" + Util.escapeChar(theChunk(theTokenEnd)) + "'"
    else
      "''"

  //---------- API for semantic actions ----------

  final override def proEmitToken[T](tokenId: Int, semVal: T): Unit =
    proEmitToken(tokenId, semVal, theChunkOffset + theTokenStart, theChunkOffset + theTokenEnd)

  final override def proEmitExpectedError(expectedChars: String): Unit =
    val actualChar = peekNextChar()
    val err = new Error.ExpectedChars(theChunkOffset + theTokenEnd, theChunkOffset + theTokenEnd + 1, expectedChars, actualChar)
    proErrorLog.addError(err)

  final override def proEmitError(message: String, start: Long, end: Long): Unit =
    val err = new Error.Custom(start, end, message)
    proErrorLog.addError(err)

  final override def proEmitError(message: String): Unit =
    proEmitError(message, theChunkOffset + theTokenStart, theChunkOffset + theTokenEnd)

  final inline def proTokenStart: Long = theChunkOffset + theTokenStart
  final inline def proTokenEnd: Long = theChunkOffset + theTokenEnd
  final inline def proTokenChunkStart: Long = theTokenStart
  final inline def proTokenChunkEnd: Long = theTokenEnd

  final inline def proSliceStart(): Int = theTokenEnd - theTokenStart
  final inline def proSliceEnd(): Int = theTokenEnd - theTokenStart
  final inline def proCaptureSlice(i: Int, j: Int): String = theChunk.substring(theTokenStart + i, theTokenStart + j)
  final inline def proCaptureChar(): Char = theChunk(theTokenEnd)

  final inline def proProceed(): Unit =
    this.theTokenEnd += 1

  final inline def proAccept(): Unit =
    this.theTokenStart = theTokenEnd
    this.theTokenCut = theTokenEnd

  final inline def proBacktrack(): Unit =
    this.theTokenEnd = theTokenCut

  final inline def proBacktrackToMarker(i: Int): Unit =
    val x = theTokenStart + i
    this.theTokenEnd = x
    this.theTokenCut = x

  final inline def proCut(): Unit =
    this.theTokenCut = theTokenEnd

  final inline def proMark(): Int = theTokenEnd - theTokenStart

  final def proHalt(): Unit =
    this.proState = -1

  final def proPushState(lastState: Short): Unit =
    val n = theStack.size
    if theStackSize == n then
      val newStack = new Array[Short](2 * n)
      System.arraycopy(theStack, 0, newStack, 0, n)
      this.theStack = newStack
    theStack(theStackSize) = lastState
    this.theStackSize += 1

  final def proPopState(): Unit =
    this.theStackSize -= 1
    this.proState = theStack(theStackSize)


object Felix:
  final val initialStackSize = 5

  trait Blueprint:
    val proStateTable: Array[Short]
    val proActionTable: Array[Short]
    val proFastCharClass: Array[Byte]
    val proSlowCharClassBST: Array[Short]
    val proSlowCharClassLUT: Array[Byte]
