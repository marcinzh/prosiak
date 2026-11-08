package prosiak.runtime


final class TokenQueue(consumer: Parser, initialCapacity: Int):
  private var elements = Array.fill[Token](initialCapacity)(new Token)
  private var end: Int = 0

  def reset(): Unit =
    for i <- 0 until end do
      elements(i).clear()
    end = 0

  def push(): Token =
    if end == elements.size then
      drain()
    val token = elements(end)
    end = end + 1
    token

  def drain(): Unit =
    var i = 0
    var ok = true
    while i != end && ok do
      val token = elements(i)
      ok = consumer.proConsumeToken(token)
      token.clear()
      i = i + 1
    end = 0
