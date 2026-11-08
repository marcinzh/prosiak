package prosiak.generator.frontend.ast.defn
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.frontend.ast.expr.Expr


final case class Stage(
  val kind: StageKind,
  val rules: Vector[RuleDefn],
  val allDefns: Vector[Defn], //// Includes rules & tokens, mixed.
):
  lazy val targets: Vector[RuleDefn] = rules.filter(_.isTarget)
  lazy val rulesByName: Map[String, RuleDefn] = rules.map(d => d.name -> d).toMapSafe
  lazy val deepExpr: Vector[Expr] = rules.flatMap(_.deepExprIter)
  def deepExprIter: Iterator[Expr] = rules.iterator.flatMap(_.deepExprIter)


object Stage:
  object Lexical:
    def raw(defns: Vector[Defn]) = Stage(StageKind.Lexical, Vector(), defns)

  object Syntactical:
    def raw(defns: Vector[Defn]) = Stage(StageKind.Syntactical, Vector(), defns)


enum StageKind:
  case Lexical
  case Syntactical

  def name: String = toString.toLowerCase
  def isLexical = this == Lexical
  def isSyntactical = this == Syntactical
