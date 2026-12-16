package statements

import ast.ASTNode
import parser.Grammar
import parser.StatementParser
import parser.TokenCursor
import parser.callsPrintln
import parser.namesFunction

/**
 * Una llamada a función usada sola como sentencia, como `readInput("Nombre: ");`.
 *
 * Las funciones las define el vocabulario de cada versión en el lexer (en 1.1, `readInput` y
 * `readEnv`); un nombre que el lexer no conoce llega como IDENTIFIER, así que `foo(1);` no es de
 * esta sentencia y da "No statement starts with 'foo'".
 *
 * La llamada en sí es una expresión (un [ast.FunctionNode]) y la lee el [parser.ExpressionParser],
 * igual que cuando aparece a la derecha de un `=`. Esta clase sólo agrega el `;` del final.
 * Por eso cualquier expresión que empiece con una función pasa el parser, por ejemplo
 * `readInput("a") + 1;`: el resultado se calcula y se descarta.
 */
class CallStatement : StatementParser {
    /**
     * Empieza con un token FUNCTION que no sea `println`.
     *
     * `println` también es FUNCTION, pero tiene su propia sentencia ([PrintlnStatement]). Sin el
     * `!callsPrintln` las dos dirían que sí ante `println(...)` y [Grammar.parseStatement]
     * lo rechazaría como "Ambiguous grammar". La gramática no elige por orden: cada `startsAt`
     * tiene que excluir lo que es de otra sentencia.
     */
    override fun startsAt(cursor: TokenCursor): Boolean {
        val token = cursor.peek() ?: return false
        return token.namesFunction && !token.callsPrintln
    }

    /**
     * Lee la expresión entera (el nombre, `(`, el argumento y `)` los pide el ExpressionParser),
     * consume el `;` y devuelve el nodo de la expresión tal cual, sin envolverlo.
     *
     * Los errores de la llamada salen del ExpressionParser, como `readInput = 3;` →
     * "Expected '(' after readInput but found '='". El de acá es el del `;`:
     * `readInput("a") 5;` → "Expected ';' at the end of the statement but found '5'".
     */
    override fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode {
        val expression = grammar.parseExpression(cursor)
        cursor.endStatement()
        return expression
    }
}
