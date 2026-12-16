package parser

import ast.ASTNode
import ast.BlockNode
import statements.AssignmentStatement
import statements.CallStatement
import statements.DeclarationStatement
import statements.IfStatement
import statements.PrintlnStatement
import version.Version

/**
 * Las sentencias que una versión de PrintScript sabe leer, y las reglas para leerlas en cualquier
 * lugar del programa: en el nivel superior o dentro de un bloque.
 */
class Grammar(
    private val statements: List<StatementParser>,
) {
    /** Lee la sentencia que empieza en el cursor, sea cual sea. */
    fun parseStatement(cursor: TokenCursor): ASTNode {
        val first = cursor.peek() ?: throw ParserException("Expected a statement but the code ended")
        if (first.closesBlock) throw ParserException("se encontró un \"}\" que no cierra ningún bloque", listOf(first))

        val candidates = statements.filter { it.startsAt(cursor) }
        val statement =
            when (candidates.size) {
                0 -> throw ParserException("No statement starts with '${first.value}'", listOf(first))
                1 -> candidates.single()
                else -> error("Ambiguous grammar: ${candidates.joinToString { it::class.simpleName.orEmpty() }} all start here")
            }
        return statement.parse(cursor, this)
    }

    /** Lee una expresión: lo que va después de un `=`, dentro de un `println(…)` o como argumento. */
    fun parseExpression(cursor: TokenCursor): ASTNode = ExpressionParser.parse(cursor)

    /**
     * Lee un bloque `{ … }` con sus sentencias, usando esta misma gramática. Es lo que comparten
     * todas las sentencias que tienen cuerpo.
     */
    fun parseBlock(cursor: TokenCursor): BlockNode {
        val open = cursor.expect("'{'") { it.opensBlock }
        cursor.enterBlock()
        val body = mutableListOf<ASTNode>()
        while (cursor.peek()?.closesBlock == false) {
            body.add(parseStatement(cursor))
        }
        if (cursor.isAtEnd()) throw ParserException("Expected '}' to close this block but the code ended", listOf(open))
        cursor.next()
        cursor.exitBlock()
        return BlockNode(body, body.firstOrNull()?.position ?: open.getPosition())
    }

    companion object {
        /** 1.1 es 1.0 más el `if`. */
        fun forVersion(version: Version): Grammar = Grammar(statementsFor(version))

        private fun statementsFor(version: Version): List<StatementParser> =
            when (version) {
                Version.V1_0 -> listOf(DeclarationStatement(), AssignmentStatement(), PrintlnStatement(), CallStatement())
                Version.V1_1 -> statementsFor(Version.V1_0) + IfStatement()
            }
    }
}
