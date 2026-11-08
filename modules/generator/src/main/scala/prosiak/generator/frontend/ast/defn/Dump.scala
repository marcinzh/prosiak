package prosiak.generator.frontend.ast.defn
import turbolift.!!
import turbolift.bindless._
import prosiak.generator.common.infra.DumpFx


private[defn] object Dump:
  def apply(root: Root, label: String): Unit !! DumpFx =
    DumpFx.banner(label):
      `do`:
        val walls = root.walls.filter(_.lines.nonEmpty)
        if walls.nonEmpty then
          DumpFx.section("Walls of Text:"):
            `do`:
              for wall <- walls do
                DumpFx.section(wall.kind.toString):
                  `do`:
                    for line <- wall.lines do
                      DumpFx.line(line.toString).!
                .!
          .!

        if root.configMods.nonEmpty then
          DumpFx.section("Config Modifiers:"):
            `do`:
              for x <- root.configMods do
                DumpFx.line(x.toString).!
          .!
          DumpFx.line.!

        if root.tokens.nonEmpty then
          DumpFx.section("Tokens:"):
            `do`:
              for d <- root.tokens do
                DumpFx.line(d.toString).!
          .!
          DumpFx.line.!

        if root.keywords.nonEmpty then
          DumpFx.section("Keywords:"):
            `do`:
              DumpFx.line(root.keywords.mkString(" ")).!
          .!
          DumpFx.line.!

        for stage <- root.stages do
          if stage.rules.nonEmpty then
            DumpFx.section(s"${stage.kind} rules:"):
              `do`:
                for rule <- stage.rules do
                  rule.rhs.toStringPerLine match
                    case Vector(x) => DumpFx.line(s"${rule.targetPrefix}${rule.nameAndTypeToString} = $x").!
                    case xs =>
                        DumpFx.line(s"${rule.nameAndTypeToString} =").!
                        DumpFx.indent:
                          `do`:
                            for x <- xs do
                              DumpFx.line(s"| $x").!
                        .!
            .!
            DumpFx.line.!


  extension (thiz: Option[TypeSpec])
    private def toStr: String =
      thiz match
        case None => "_"
        case Some(t) => t.toString


  def dumpTypes(root: Root): Unit !! DumpFx =
    DumpFx.banner("Types"):
      `do`:
        if root.tokens.nonEmpty then
          DumpFx.section("Tokens types:"):
            `do`:
              for x <- root.tokens do
                DumpFx.line(s"#${x.name} : ${x.typ}").!
          .!

        for stage <- root.stages do
          DumpFx.section(s"${stage.kind} types:"):
            `do`:
              for x <- stage.rules do
                DumpFx.line(s"${x.name} : ${x.typ}").!
          .!


  def dumpTypesDeep(root: Root): Unit !! DumpFx =
    DumpFx.banner("Deep Types"):
      `do`:
        for rule <- root.lexicalStage.rules do
          DumpFx.section(s"rule: ${rule.name}"):
            `do`:
              for expr <- rule.deepExpr do
                DumpFx.line(s"expr = ${expr}").!
                DumpFx.line(s"type = ${expr.typ}").!
                DumpFx.line.!
          .!
