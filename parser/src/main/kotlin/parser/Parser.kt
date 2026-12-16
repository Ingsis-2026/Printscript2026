package parser

import ast.ASTNode
import token.Token
import version.Version

/**
 * Convierte tokens en nodos del AST, una sentencia por vez.
 *
 * No sabe nada de ninguna sentencia en particular: le pide a la [Grammar] la que empieza donde
 * está el cursor, y esa sentencia consume sus propios tokens.
 */
class Parser(
    private val grammar: Grammar = Grammar.forVersion(Version.V1_1),
) {
    companion object {
        fun forVersion(version: Version): Parser = Parser(Grammar.forVersion(version))

        /** Para quien recibe la versión como texto, como el TCK. */
        fun forVersion(version: String): Parser = forVersion(Version.parse(version))
    }

    /**
     * Convierte un flujo de tokens en un flujo de nodos, de forma perezosa.
     *
     * Cada sentencia se lee recién cuando el consumidor pide el nodo siguiente, así que un fuente
     * que no cabe en memoria puede recorrerse de punta a punta: se retiene sólo la sentencia en
     * curso y, como mucho, el token que sigue.
     */
    fun execute(tokens: Sequence<Token>): Sequence<ASTNode> =
        sequence {
            val cursor = TokenCursor(tokens.iterator())
            if (cursor.isAtEnd()) throw ParserException("Error: No valid code.")
            while (!cursor.isAtEnd()) {
                yield(grammar.parseStatement(cursor))
            }
        }

    /** Variante que materializa el resultado, para los usos que ya tienen todo en memoria. */
    fun execute(tokens: List<Token>): List<ASTNode> = execute(tokens.asSequence()).toList()
}
