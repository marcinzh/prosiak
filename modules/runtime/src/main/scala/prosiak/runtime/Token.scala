package prosiak.runtime


final class Token:
  var id: Int = 0
  var semVal: Any = null
  var start: Long = 0
  var end: Long = 0
  inline def clear() = semVal = null
