package parser

import ast.ASTNode
import ast.BinaryNode
import ast.FunctionNode
import ast.IdentifierNode
import ast.LiteralKind
import ast.LiteralNode
import ast.Operator
import ast.ValueNode
import token.Token
import token.TokenType

/**
 * Lee una expresión desde el cursor y se detiene en el primer token que no puede continuarla,
 * como el `;` o el `)` que la cierra. Es el único lugar del parser que arma expresiones.
 *
 * La precedencia es una tabla: agregar un operador es agregar una entrada a [PRECEDENCE].
 */
internal object ExpressionParser {
    /** Cuanto más alto el número, más liga el operador: en `a + b * c` el `*` va primero. */
    private val PRECEDENCE =
        mapOf(
            Operator.PLUS to 1,
            Operator.MINUS to 1,
            Operator.TIMES to 2,
            Operator.DIVIDE to 2,
        )

    private val OPERATORS = Operator.entries.associateBy { it.symbol }

    private val OPERAND_TYPES =
        setOf(TokenType.IDENTIFIER, TokenType.NUMBERLITERAL, TokenType.STRINGLITERAL, TokenType.BOOLEANLITERAL)

    fun parse(cursor: TokenCursor): ASTNode = operation(cursor, minimumPrecedence = 0)

    /** Para quien tiene los tokens de una expresión sola: tienen que formar una expresión entera. */
    fun parse(tokens: List<Token>): ASTNode {
        val cursor = TokenCursor(tokens)
        val expression = parse(cursor)
        val extra = cursor.peek()
        if (extra != null) throw ParserException("Unexpected '${extra.value}' after the expression", listOf(extra))
        return expression
    }

    /**
     * Lee operandos unidos por operadores que ligan al menos [minimumPrecedence].
     *
     * El operando derecho se lee pidiendo una precedencia mayor, así que `a - b - c` queda
     * `(a - b) - c` y `a + b * c` queda `a + (b * c)`.
     */
    private fun operation(
        cursor: TokenCursor,
        minimumPrecedence: Int,
    ): ASTNode {
        var left = operand(cursor)
        while (true) {
            val token = cursor.peek() ?: break
            val operator = operatorOf(token) ?: break
            val precedence = PRECEDENCE[operator] ?: break
            if (precedence < minimumPrecedence) break
            cursor.next()
            val right = operation(cursor, precedence + 1)
            left = BinaryNode(left = left, right = right, operator = operator, position = token.getPosition())
        }
        return left
    }

    private fun operatorOf(token: Token): Operator? = if (token.getType() == TokenType.OPERATOR) OPERATORS[token.value] else null

    /** Un valor suelto: un literal, una variable, una llamada o una expresión entre paréntesis. */
    private fun operand(cursor: TokenCursor): ASTNode {
        val token = cursor.expect("an expression") { true }
        return when {
            token.opensParenthesis -> parenthesized(cursor)
            token.namesFunction -> call(token, cursor)
            token.getType() in OPERAND_TYPES -> token.toValue()
            else -> throw ParserException("Expected an expression but found '${token.value}'", listOf(token))
        }
    }

    private fun parenthesized(cursor: TokenCursor): ASTNode {
        val inside = parse(cursor)
        cursor.expect("')'") { it.closesParenthesis }
        return inside
    }

    /** Una llamada como `readInput("nombre?")`: el argumento es otra expresión. */
    private fun call(
        name: Token,
        cursor: TokenCursor,
    ): FunctionNode {
        if (name.callsPrintln) throw ParserException("println is a statement, not a value", listOf(name))
        cursor.expect("'(' after ${name.value}") { it.opensParenthesis }
        if (cursor.peek()?.closesParenthesis == true) throw ParserException("${name.value} needs an argument", listOf(name))
        val argument = parse(cursor)
        cursor.expect("')' to close the call to ${name.value}") { it.closesParenthesis }
        return FunctionNode(functionName = name.value, expression = argument, position = name.getPosition())
    }
}

/**
 * El único lugar donde la clase de un token pasa a ser un nodo de valor del árbol: un nombre es un
 * [IdentifierNode] y un valor escrito es un [LiteralNode] con su [LiteralKind].
 */
internal fun Token.toValue(): ValueNode =
    when (getType()) {
        TokenType.IDENTIFIER -> IdentifierNode(name = value, position = getPosition())
        TokenType.NUMBERLITERAL -> literal(LiteralKind.NUMBER)
        TokenType.STRINGLITERAL -> literal(LiteralKind.STRING)
        TokenType.BOOLEANLITERAL -> literal(LiteralKind.BOOLEAN)
        else -> throw ParserException("Expected a value but found '$value'", listOf(this))
    }

private fun Token.literal(kind: LiteralKind): LiteralNode = LiteralNode(value = value, kind = kind, position = getPosition())
