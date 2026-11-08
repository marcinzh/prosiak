package prosiak.runtime
import Larry.{StackElement, PENDING, SUCCESS, FAILURE}


abstract class Larry(_errorLog: ErrorLog) extends Parser(_errorLog) with Larry.Blueprint:
  private var theStatus: Int = PENDING
  private var theStack: Array[StackElement] = null
  private var theStackSize: Int = 0

  init()

  //---------- abstract ----------

  protected def proInvokeReductor(which: Int): Any

  //---------- API for semantic actions ----------

  protected var proReductionSize: Int = 0

  protected final def proArg(i: Int): Any = theStack(theStackSize - proReductionSize + i).semVal
  protected final def proArgStart(i: Int): Long = theStack(theStackSize - proReductionSize + i).start
  protected final def proArgEnd(i: Int): Long = theStack(theStackSize - proReductionSize + i).end
  protected final def proStart: Long = theStack(theStackSize - proReductionSize).start
  protected final def proEnd: Long = theStack(theStackSize - 1).end

  //---------------------------

  private final def init(): Unit =
    this.theStatus = PENDING

    if theStack == null || theStack.size != Larry.initialStackCapacity then
      this.theStack = new Array[StackElement](Larry.initialStackCapacity)
      var i: Int = 0
      while i < theStack.size do
        theStack(i) = new StackElement
        i += 1

    this.theStackSize = 1
    getTop.state = 0

  //---------- Stack management ----------

  private final def getTop: StackElement = theStack(theStackSize - 1)

  private final def getTopState: Int = getTop.state

  private final def push(): StackElement =
    this.theStackSize += 1
    val oldCapacity = theStack.size
    if theStackSize == oldCapacity then
      val newCapacity = oldCapacity * 2
      val newStack = new Array[StackElement](newCapacity)
      var i: Int = 0
      while i < oldCapacity do
        newStack(i) = theStack(i)
        i += 1
      while i < newCapacity do
        newStack(i) = new StackElement
        i += 1
      this.theStack = newStack
    end if
    getTop
  
  private final def garbage(n: Int): Unit =
    var i: Int = 0
    while i < n do
      theStack(theStackSize + i).clear()
      i += 1

  //---------- abstract Parser's overrides ----------

  final override def proReset(): Unit =
    if theStackSize != Larry.initialStackCapacity then
      this.theStackSize = 0
      this.theStack = null
    init()
    proOnReset()

  final override def proFail(): Unit = this.theStatus = FAILURE

  final override def proGetStatus: Int = theStatus

  final override def proGetResult: Any = theStack(1).semVal

  final override def proConsumeToken(token: Token): Boolean =
    theStatus match
      case PENDING =>
        var action: Int = proActionTable(proActionStride * getTopState + token.id)

        //// Do all reductions possible with current token
        while action < 0 do
          val reduction: Int = -(action + 1)
          val reductionSize: Int = proReductionSizes(reduction)
          this.proReductionSize = reductionSize
          val reductionSymbol: Int = proReductionSymbols(reduction)
          val newStartOffset: Long = theStack(theStackSize - reductionSize).start
          val newEndOffset: Long = theStack(theStackSize - 1).end
          val newSemVal: Any = proInvokeReductor(reduction)
          this.theStackSize -= reductionSize
          val returnState: Int = getTopState
          garbage(reductionSize)
          val e: StackElement = push()
          e.semVal = newSemVal
          e.start = newStartOffset
          e.end = newEndOffset
          val nextState: Int = proGotoTable(proGotoStride * returnState + reductionSymbol)
          e.state = nextState
          action = proActionTable(proActionStride * nextState + token.id)
        end while

        //// Shift
        if action > 0 then
          val nextState: Int = action - 1
          val e: StackElement = push()
          e.semVal = token.semVal
          e.start = token.start
          e.end = token.end
          e.state = nextState

          // The `%eof` token
          if token.id == 0 then
            this.theStatus = SUCCESS
            false
          else
            true
        else
          //// action == 0
          proErrorLog.addError(Error.UnexpectedToken(token.start, token.end, proTokenNames(token.id)))
          proFail()
          false
      case SUCCESS | FAILURE => false
  end proConsumeToken


object Larry:
  // `this.theStatus`
  export Parser.{PENDING, SUCCESS, FAILURE}

  final val initialStackCapacity = 50

  trait Blueprint:
    val proActionStride: Int
    val proActionTable: Array[Short]
    val proGotoStride: Int
    val proGotoTable: Array[Short]
    val proReductionSymbols: Array[Short]
    val proReductionSizes: Array[Byte]
    val proTokenNames: Array[String]

  final class StackElement:
    var state: Int = 0
    var semVal: Any = null
    var start: Long = 0
    var end: Long = 0
    inline def clear(): Unit = semVal = null
