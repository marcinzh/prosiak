package prosiak.generator.middle.larry.bisonlike
import scala.util.chaining._
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.TextExtensions._


final case class TableLR1 private (states: Vector[StateLR1]):
  require(states.isSortedBy(_.stateLR0))
  require(states.isDistinctBy(_.stateLR0))
  def toMultilineString: String = states.map(_.toMultilineString).mkString("\n\n")


object TableLR1:
  def make(statesUnsorted: Vector[StateLR1]) = new TableLR1(statesUnsorted.sortBy(_.stateLR0))

  def fromMultilineString(str: String): TableLR1 =
    str.properSplit("\n\n")
    .map(StateLR1.fromMultilineString)
    .pipe(make)

//------------------------------------------

final case class StateLR0(items: Vector[ItemLR0]) extends Ordered[StateLR0]:
  require(items.isSorted)
  require(items.isDistinct)
  override def compare(that: StateLR0): Int = items `compareAll` that.items
  def toMultilineString: String = items.mkString("\n")


final case class StateLR1 private (items: Vector[ItemLR1], stateLR0: StateLR0):
  def toMultilineString: String = items.mkString("\n")


object StateLR1:
  def make(itemsUnsorted: Vector[ItemLR1]): StateLR1 =
    val items = itemsUnsorted.sortBy(_.itemLR0)
    val stateLR0 = StateLR0(items.map(_.itemLR0))
    new StateLR1(items, stateLR0)

  def fromMultilineString(str: String): StateLR1 =
    str.properSplit("\n")
    .map(ItemLR1.fromString)
    .pipe(make)

//------------------------------------------

final case class ItemLR0(lhs: String, pre: Vector[String], post: Vector[String]) extends Ordered[ItemLR0]:
  override def toString: String =
    val a = pre.mkString(" ")
    val b = post.mkString(" ")
    val rhs = List(a, ".", b).filter(_.nonEmpty).mkString(" ")
    s"$lhs = $rhs"

  override def compare(that: ItemLR0): Int =
    (lhs `compare` that.lhs) `orElseCompare`:
      (pre `compareAll` that.pre) `orElseCompare`:
        (post `compareAll` that.post) 


final case class ItemLR1 private (itemLR0: ItemLR0, looka: Vector[String]):
  export itemLR0.{lhs, pre, post}

  override def toString: String =
    val a = pre.mkString(" ")
    val b = post.mkString(" ")
    def c = if looka.isEmpty then "" else looka.mkString("{", " ", "}")
    val rhs = List(a, ".", b, c).filter(_.nonEmpty).mkString(" ")
    s"$lhs = $rhs"


object ItemLR1:
  def make(lhs: String, pre: Vector[String], post: Vector[String], looka: Vector[String]): ItemLR1 =
    require(looka.isDistinct)
    ItemLR1(ItemLR0(lhs, pre, post), looka.sorted)

  private val hasLA = raw"(.+) \{(.+)\}".r
  private val parts = raw"([^ ]+) = (.*)\.(.*)".r

  def fromString(str: String): ItemLR1 =
    val srsly = str match
      case hasLA(rest, la) => (rest, la.properSplit(' '))
      case rest => (rest, Vector())
    val (parts(lhs, pre, post), la) = srsly: @unchecked
    def spl(s: String) = s.trim.properSplitNonEmpty(' ')
    ItemLR1.make(lhs, spl(pre), spl(post), la)
