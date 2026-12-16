package statements

import ast.ASTNode
import ast.ConditionalNode
import ast.NilNode
import parser.Grammar
import parser.ParserException
import parser.StatementParser
import parser.TokenCursor
import parser.closesParenthesis
import parser.continuesConditional
import parser.opensParenthesis
import parser.startsConditional
import parser.toLiteral
import token.TokenType

/**
 * `if (condición) { … }` con un `else { … }` opcional. Sólo está en la gramática de 1.1: en 1.0
 * el lexer no conoce `if` y lo manda como un nombre de variable.
 *
 * La condición es un único token, una variable o `true`/`false`, porque el lenguaje no tiene
 * comparaciones: `if (x > 1)` falla en el `>` con
 * "Expected closing parenthesis after the condition but found '>'".
 *
 * Los cuerpos los lee [Grammar.parseBlock] con la misma gramática, así que adentro puede ir
 * cualquier sentencia de 1.1, otros `if` incluidos. No termina con `;`: la termina el `}` del
 * último bloque, y un `;` de más (`if (x) {};`) queda como sentencia aparte y da
 * "No statement starts with ';'".
 */
class IfStatement : StatementParser {
    /**
     * Empieza con el token `if` (tipo CONDITIONAL). El `(` no se mira acá sino en [parse], para
     * que `if x {}` dé "Expected an opening parenthesis after 'if' but found 'x'".
     */
    override fun startsAt(cursor: TokenCursor): Boolean = cursor.peek()?.startsConditional == true

    /**
     * Consume `if`, `(`, la condición, `)` y el bloque; después, si el siguiente token es `else`,
     * lo consume y lee su bloque. Devuelve un [ConditionalNode] ubicado en la condición, con
     * [NilNode] como rama else cuando no hay `else`.
     *
     * Casos del else:
     * - `else if` se rechaza a propósito con "\"else if\" is not supported"; sin ese chequeo
     *   el error sería un "Expected '{' but found 'if'" menos claro.
     * - Un segundo `else` ya no es de este `if`: [TokenCursor.nextIf] consume uno solo, el `if`
     *   termina, y el `else` sobrante llega a [Grammar.parseStatement] →
     *   "No statement starts with 'else'".
     */
    override fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode {
        cursor.next()
        cursor.expect("an opening parenthesis after 'if'") { it.opensParenthesis }
        val condition =
            cursor
                .expect("a variable or boolean as the condition") {
                    it.getType() == TokenType.BOOLEANLITERAL ||
                        it.getType() == TokenType.IDENTIFIER
                }.toLiteral()
        cursor.expect("closing parenthesis after the condition") { it.closesParenthesis }
        val thenBlock = grammar.parseBlock(cursor)
        val elseToken = cursor.nextIf { it.continuesConditional }
        val elseBlock =
            if (elseToken == null) {
                NilNode
            } else {
                val next = cursor.peek()
                if (next?.startsConditional == true) {
                    throw ParserException("Error parsing block: \"else if\" is not supported", listOf(next))
                }
                grammar.parseBlock(cursor)
            }
        return ConditionalNode(condition, thenBlock, elseBlock, position = condition.position)
    }
}
