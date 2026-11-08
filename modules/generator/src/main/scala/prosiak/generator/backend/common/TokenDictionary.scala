package prosiak.generator.backend.common
import prosiak.generator.common.MiscExtensions._
import prosiak.generator.common.TextExtensions._
import prosiak.generator.frontend.ast.defn.Root
import prosiak.generator.frontend.typ.Type
import prosiak.generator.backend.common.language.Language.EncodedTokenNameTable


final case class TokenDictionary(
  keywordToTokenId: Map[String, Int],
  hashtagToTokenId: Map[String, Int],
  hashtagToType: Map[String, Type],
  tokenNames: Vector[String],
):
  def eofTokenId: Int = 0
  def encode: String = tokenNames.mkString("\n").quote
  def embed: EncodedTokenNameTable = EncodedTokenNameTable(encode)


object TokenDictionary:
  def make(root: Root): TokenDictionary =
    val names =
      Vector("%eof") ++
      root.keywords.map(_.quote) ++
      root.tokens.map(x => s"#${x.name}")
    val base1 = 1
    val base2 = base1 + root.keywords.size
    TokenDictionary(
      tokenNames = names,
      keywordToTokenId = root.keywords.zipWithIndex.toMap.mapValuesFix(_ + base1),
      hashtagToTokenId = root.tokens.map(_.name).zipWithIndex.toMap.mapValuesFix(_ + base2),
      hashtagToType = root.tokens.map(x => (x.name, x.typ)).toMap,
    )
