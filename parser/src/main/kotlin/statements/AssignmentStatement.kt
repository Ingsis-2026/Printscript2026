package statements

import ast.ASTNode
import ast.AssignationNode
import parser.Grammar
import parser.StatementParser
import parser.TokenCursor
import token.TokenType

/**
 * `x = expresión;` sobre una variable ya declarada, por ejemplo `total = total + 1;`.
 *
 * Que la variable exista, que no sea `const` y que el valor sea de su tipo lo comprueba el
 * intérprete al ejecutar: el parser sólo mira la forma.
 */
class AssignmentStatement : StatementParser {
    /**
     * Empieza con un nombre de variable seguido de `=`. Es la única sentencia que mira dos tokens
     * por delante ([TokenCursor.peek] con offset 1) y sigue sin consumir nada.
     *
     * Con el nombre solo no alcanza para saber que es una asignación: el `=` es lo que la
     * distingue. Si mañana se agrega otra sentencia que empiece con un nombre (por ejemplo
     * `x++;`), las dos no chocan. Por lo mismo, `x 5;` no es de ninguna sentencia y da
     * "No statement starts with 'x'".
     */
    override fun startsAt(cursor: TokenCursor): Boolean =
        cursor.peek()?.getType() == TokenType.IDENTIFIER && cursor.peek(1)?.getType() == TokenType.ASSIGNATION

    /**
     * Consume el nombre, el `=`, la expresión y el `;`, y devuelve un [AssignationNode] ubicado
     * en el `=`.
     *
     * El `=` se pide con `expect` aunque [startsAt] ya lo vio: [parse] no supone que alguien
     * llamó antes a [startsAt], y el token hace falta igual para la posición del nodo.
     *
     * Errores típicos: `x = ;` → "Expected an expression but found ';'" (del ExpressionParser);
     * `x = 2` al final del archivo → "Expected ';' at the end of the statement but the code ended".
     */
    override fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode {
        val id = cursor.next()
        val assignation = cursor.expect("'=' after '${id.value}'") { it.getType() == TokenType.ASSIGNATION }
        val expression = grammar.parseExpression(cursor)
        cursor.endStatement()
        return AssignationNode(id.value, expression, position = assignation.getPosition())
    }
}
