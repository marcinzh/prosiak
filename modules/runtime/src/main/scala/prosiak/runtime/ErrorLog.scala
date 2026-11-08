package prosiak.runtime


final class ErrorLog(maxErrors: Int):
  private val errorBuf = new collection.mutable.ArrayBuffer[Error]

  def reset(): Unit = errorBuf.clear()

  def contents = errorBuf.toVector

  def addError(error: Error): Unit =
    if errorBuf.size < maxErrors then
      errorBuf += error
