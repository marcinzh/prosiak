package prosiak.generator.middle.larry.dot
import prosiak.generator.common.TextExtensions._


final case class DotSample(
  grammar: String,
  nullable: Set[String],
  firstSet: Map[String, Set[String]],
  followSet: Map[String, Set[String]],
):
  def dump() =
    println(s"Grammar:")
    for line <- grammar.properSplit('\n') do
      println(s"\t$line")
    println(s"Nullable:")
    println(s"\t${nullable.toVector.sorted.mkString(" ")}")
    for (name, set) <- List("First" -> firstSet, "Follow" -> followSet) do
      println(s"$name:")
      for (a, bs) <- set.toVector.sortBy(_._1) do
        println(s"\t$a -> ${bs.toVector.sorted.mkString(" ")}")


object DotSample:
  def registry = List(sample1, sample2, sample3, sample4, sample5)

  val sample1 = """
    E  -> T E2
    E2 -> + T E2 | ε
    T  -> F T2
    T2 -> * F T2 | ε
    F  -> ( E ) | id

    E  -> ( id
    E2 -> + ε
    T  -> ( id
    T2 -> * ε
    F  -> ( id

    E  -> $ )  
    E2 -> $ )  
    T  -> + $ )
    T2 -> + $ )
    F  -> * + $ )
  """

  val sample2 = """
    S -> a B D h
    B -> c C
    C -> b C | ε
    D -> E F
    E -> g | ε
    F -> f | ε

    S -> a
    B -> c
    C -> b ε
    D -> g f ε
    E -> g ε
    F -> f ε

    S -> $ 
    B -> g f h
    C -> g f h
    D -> h
    E -> f h
    F -> h 
  """

  val sample3 = """
    S -> A C B | C b b | B a
    A -> d a | B C
    B -> g | ε
    C -> h | ε

    S -> d g h ε b a
    A -> d g h ε
    B -> g ε
    C -> h ε

    S -> $
    A -> h g $
    B -> a $ h g
    C -> b g $ h
  """

  val sample4 = """
    S -> A a
    A -> B D
    B -> b | ε
    D -> d | ε

    S -> a b d
    A -> b d ε
    B -> b ε 
    D -> d ε 

    S -> $
    A -> a
    B -> a d
    D -> a
  """

  val sample5 = """
    C -> P F class id X Y
    P -> public | ε
    F -> final | ε
    X -> extends id | ε
    Y -> implements I | ε
    I -> id J
    J -> , I | ε

    C -> class final public
    P -> public ε
    F -> final ε
    X -> extends ε
    Y -> implements ε
    I -> id
    J -> , ε

    C -> $
    P -> class final
    F -> class
    X -> implements $
    Y -> $
    I -> $
    J -> $
  """
