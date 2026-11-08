package prosiak.generator.middle.larry.grammar
import scala.math.Ordering
import prosiak.generator.middle.larry.vmachine.Instruction


final class CFG(
  val rules: Vector[Rule],
  val terminals: Vector[Terminal],
  val nonTerminals: Vector[NonTerminal],
  val targets: Vector[NonTerminal],
):
  lazy val rulesGrouped: Vector[Vector[Rule]] =
    val m = rules.groupBy(_.lhs)
    rules.map(_.lhs).distinct.map(m)

  given codec: TermiSet.Codec = new TermiSet.Codec(terminals)

  given terminalOrdering: Ordering[Terminal] = new:
    override def compare(a : Terminal, b : Terminal) = codec.toIndex(a) compare codec.toIndex(b)

  def dump = Dump(this)

  def augmented(addEof: Boolean = true): CFG =
    val (augRules, augNonts) =
      targets.map: oldTarget0 =>
        val oldTarget @ NonTerminal.Original(_) = oldTarget0: @unchecked
        val newTarget = NonTerminal.Augmented(oldTarget)
        val (rhs, ins) = addEof match
          case true => (Vector[Symb](oldTarget, Terminal.Eof), Instruction.selectFirstOf(2))
          case false => (Vector[Symb](oldTarget), Instruction.Pass)
        val newRule = new Rule(newTarget, rhs, ins)
        (newRule, newTarget)
      .unzip

    new CFG(
      rules = rules ++ augRules,
      terminals = terminals,
      nonTerminals = nonTerminals ++ augNonts,
      targets = augNonts,
    )

