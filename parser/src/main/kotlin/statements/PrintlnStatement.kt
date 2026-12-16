package statements

import ast.ASTNode
import ast.PrintNode
import parser.Grammar
import parser.StatementParser
import parser.TokenCursor
import parser.callsPrintln
import parser.closesParenthesis
import parser.opensParenthesis

/**
 * `println(expresión);`, por ejemplo `println("Hola " + nombre);`. Está en 1.0 y en 1.1.
 *
 * Los paréntesis son de la sentencia, no de la expresión: se piden acá con [TokenCursor.expect]
 * y lo que queda entre ellos lo lee el [parser.ExpressionParser]. Si la expresión trae paréntesis
 * propios, como `println((1 + 2) * 3);`, esos sí los lee el ExpressionParser.
 *
 * Errores que salen de acá (el resto sale del ExpressionParser o del cursor):
 * - `println 5;` → "Expected an opening parenthesis after 'println' but found '5'"
 * - `println(5;` → "Expected a closing parenthesis after the expression but found ';'"
 * - `println(5)` → "Expected ';' at the end of the statement but the code ended"
 */
class PrintlnStatement : StatementParser {
    /**
     * Empieza con el token `println`, que el lexer marca como FUNCTION.
     *
     * Mira sólo ese token y no pide el `(`: si lo pidiera, `println 5;` no sería de ninguna
     * sentencia y el error diría "No statement starts with 'println'". Así lo reconoce como
     * println y el `expect` de [parse] dice exactamente qué falta y dónde.
     */
    override fun startsAt(cursor: TokenCursor): Boolean = cursor.peek()?.callsPrintln == true

    /**
     * Consume `println`, `(`, la expresión, `)` y el `;`, en ese orden, y devuelve un [PrintNode]
     * ubicado en el token `println`.
     *
     * Dentro de un bloque el `;` final puede faltar: [TokenCursor.endStatement] acepta el `}`
     * que cierra el bloque en su lugar, así que `if (x) { println(1) }` es válido.
     */
    override fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode {
        val println = cursor.next()
        cursor.expect("an opening parenthesis after 'println'") { it.opensParenthesis }
        val expression = grammar.parseExpression(cursor)
        cursor.expect("a closing parenthesis after the expression") { it.closesParenthesis }
        cursor.endStatement()
        return PrintNode(expression, position = println.getPosition())
    }
}
