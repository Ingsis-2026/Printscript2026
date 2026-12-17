package statements

import ast.ASTNode
import ast.BinaryNode
import ast.DataType
import ast.DeclarationNode
import ast.FunctionNode
import ast.LiteralKind
import ast.LiteralNode
import ast.NilNode
import parser.Grammar
import parser.ParserException
import parser.StatementParser
import parser.TokenCursor
import token.TokenType

/**
 * `let x: number = 5;`, `const name: string = "Ada";` o `let y: number;`.
 *
 * La lee en el orden en que se escribe: keyword, nombre, `:`, tipo y, si hay, `=` y la
 * expresión. Cada pieza se pide con [TokenCursor.expect], así que si falta o está fuera de lugar
 * el error apunta al token que apareció en su lugar.
 */
class DeclarationStatement : StatementParser {
    /** Empieza con una keyword de declaración. Cuáles hay (`let`, `const`) lo decide el vocabulario de la versión. */
    override fun startsAt(cursor: TokenCursor): Boolean = cursor.peek()?.getType() == TokenType.KEYWORD

    override fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode {
        val keyword = cursor.next()
        val name = cursor.expect("a variable name after '${keyword.value}'") { it.getType() == TokenType.IDENTIFIER }
        cursor.expect("':' after '${name.value}'") { it.getType() == TokenType.DECLARATOR }
        val typeToken = cursor.expect("a type after ':'") { it.getType() == TokenType.DATA_TYPE }
        val dataType =
            DataType.named(typeToken.value)
                ?: throw ParserException("Unknown data type ${typeToken.value}", listOf(typeToken))

        val hasValue = cursor.nextIf { it.getType() == TokenType.ASSIGNATION } != null
        val expression = if (hasValue) grammar.parseExpression(cursor) else NilNode
        cursor.endStatement()

        rejectLiteralsOfAnotherType(dataType, expression)
        return DeclarationNode(
            keyword = keyword.value,
            id = name.value,
            dataType = dataType,
            expression = expression,
            position = name.getPosition(),
        )
    }

    /**
     * Un string admite números y booleanos concatenados; los otros tipos, sólo literales propios.
     * Si la expresión llama a una función, el tipo de lo que devuelve se conoce recién al ejecutar.
     */
    private fun rejectLiteralsOfAnotherType(
        dataType: DataType,
        expression: ASTNode,
    ) {
        val nodes = nodesOf(expression).toList()
        if (nodes.any { it is FunctionNode }) return

        val literals = nodes.filterIsInstance<LiteralNode>().filter { literalTypeOf(it) != null }
        val literalTypes = literals.mapNotNull { literalTypeOf(it) }.toSet()
        val concatenatesIntoString = dataType == DataType.STRING && DataType.STRING in literalTypes
        val offending = literals.firstOrNull { literalTypeOf(it) != dataType }
        if (offending != null && !concatenatesIntoString) {
            throw ParserException(
                "declared data type ${dataType.keyword} is inconsistent with the expression",
                offending.position,
                offending.position,
            )
        }
    }

    private fun nodesOf(node: ASTNode): Sequence<ASTNode> =
        when (node) {
            is BinaryNode -> sequenceOf(node) + nodesOf(node.left) + nodesOf(node.right)
            else -> sequenceOf(node)
        }

    private fun literalTypeOf(literal: LiteralNode): DataType? =
        when (literal.kind) {
            LiteralKind.NUMBER -> DataType.NUMBER
            LiteralKind.STRING -> DataType.STRING
            LiteralKind.BOOLEAN -> DataType.BOOLEAN
            LiteralKind.IDENTIFIER -> null
        }
}
