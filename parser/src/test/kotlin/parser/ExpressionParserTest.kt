package parser

import ast.BinaryNode
import ast.FunctionNode
import ast.IdentifierNode
import ast.LiteralKind
import ast.LiteralNode
import lexer.Lexer
import lexer.TokenMapper
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import token.Token
import token.TokenPosition
import token.TokenType

class ExpressionParserTest {
    private val startPos = TokenPosition(0, 0)
    private val endPos = TokenPosition(0, 1)
    private val parser = ExpressionParser

    @Test
    fun `test single literal`() {
        val tokens = listOf(Token(TokenType.NUMBERLITERAL, "5", startPos, endPos))
        val result = parser.parse(tokens)
        assertTrue(result is LiteralNode)
        assertEquals("5", (result as LiteralNode).value)
    }

    @Test
    fun `a variable name becomes an IdentifierNode, not a literal`() {
        val tokens = listOf(Token(TokenType.IDENTIFIER, "total", startPos, endPos))
        val result = parser.parse(tokens)
        assertEquals(IdentifierNode("total", startPos), result)
    }

    @Test
    fun `test simple addition`() {
        val tokens =
            listOf(
                Token(TokenType.NUMBERLITERAL, "3", startPos, endPos),
                Token(TokenType.OPERATOR, "+", startPos, endPos),
                Token(TokenType.NUMBERLITERAL, "4", startPos, endPos),
            )
        val result = parser.parse(tokens)
        assertTrue(result is BinaryNode)
        assertEquals("+", (result as BinaryNode).operator.symbol)
        assertEquals("3", (result.left as LiteralNode).value)
        assertEquals("4", (result.right as LiteralNode).value)
    }

    @Test
    fun `test addition with parentheses`() {
        val tokens =
            listOf(
                Token(TokenType.PARENTHESIS, "(", startPos, endPos),
                Token(TokenType.NUMBERLITERAL, "3", startPos, endPos),
                Token(TokenType.OPERATOR, "+", startPos, endPos),
                Token(TokenType.NUMBERLITERAL, "4", startPos, endPos),
                Token(TokenType.PARENTHESIS, ")", startPos, endPos),
            )
        val result = parser.parse(tokens)
        assertTrue(result is BinaryNode)
        assertEquals("+", (result as BinaryNode).operator.symbol)
        assertEquals("3", (result.left as LiteralNode).value)
        assertEquals("4", (result.right as LiteralNode).value)
    }

    @Test
    fun `test multiplication has higher precedence than addition`() {
        val tokens =
            listOf(
                Token(TokenType.NUMBERLITERAL, "2", startPos, endPos),
                Token(TokenType.OPERATOR, "+", startPos, endPos),
                Token(TokenType.NUMBERLITERAL, "3", startPos, endPos),
                Token(TokenType.OPERATOR, "*", startPos, endPos),
                Token(TokenType.NUMBERLITERAL, "4", startPos, endPos),
            )
        val result = parser.parse(tokens)

        assertTrue(result is BinaryNode)
        assertEquals("+", (result as BinaryNode).operator.symbol)
        assertEquals("2", (result.left as LiteralNode).value)

        // Verify the right side is another BinaryNode for the multiplication
        assertTrue(result.right is BinaryNode)
        val rightNode = result.right as BinaryNode
        assertEquals("*", rightNode.operator.symbol)
        assertEquals("3", (rightNode.left as LiteralNode).value)
        assertEquals("4", (rightNode.right as LiteralNode).value)
    }

    private fun parseExpression(source: String) = parser.parse(Lexer(TokenMapper("1.0")).execute(source))

    @Test
    fun `a string that reads like a parenthesis is an operand`() {
        val result = parseExpression("\"(\" + 1") as BinaryNode

        assertEquals("+", result.operator.symbol)
        assertEquals(LiteralKind.STRING, (result.left as LiteralNode).kind)
        assertEquals("(", (result.left as LiteralNode).value)
    }

    @Test
    fun `a string that reads like an operator is an operand`() {
        val result = parseExpression("\"a\" + \"+\" + \"b\"") as BinaryNode

        val middle = (result.left as BinaryNode).right as LiteralNode
        assertEquals(LiteralKind.STRING, middle.kind)
        assertEquals("+", middle.value)
    }

    @Test
    fun `real parentheses still group`() {
        val result = parseExpression("(1 + 2) * 3") as BinaryNode

        assertEquals("*", result.operator.symbol)
        assertEquals("+", (result.left as BinaryNode).operator.symbol)
    }

    @Test
    fun `operators of the same level group to the left`() {
        val result = parseExpression("10 - 2 - 3") as BinaryNode

        assertEquals("-", (result.left as BinaryNode).operator.symbol)
        assertEquals("3", (result.right as LiteralNode).value)
    }

    @Test
    fun `multiplication and division also group to the left`() {
        val result = parseExpression("8 / 2 * 2") as BinaryNode

        assertEquals("*", result.operator.symbol)
        assertEquals("/", (result.left as BinaryNode).operator.symbol)
    }

    private fun parseExpression11(source: String) = parser.parse(Lexer(TokenMapper("1.1")).execute(source))

    @Test
    fun `any number of enclosing parentheses is the expression inside`() {
        val result = parseExpression("((5))") as LiteralNode

        assertEquals("5", result.value)
    }

    @Test
    fun `parentheses that close before the end do not enclose the expression`() {
        val result = parseExpression("(1) + (2)") as BinaryNode

        assertEquals("+", result.operator.symbol)
    }

    @Test
    fun `a call's argument is itself an expression`() {
        val result = parseExpression11("readInput(\"a\" + \"b\")") as FunctionNode

        assertEquals("readInput", result.functionName)
        assertEquals("+", (result.expression as BinaryNode).operator.symbol)
    }

    @Test
    fun `a call can be the left operand of an operation`() {
        val result = parseExpression11("readInput(\"a\") + \"b\"") as BinaryNode

        assertEquals("+", result.operator.symbol)
        assertEquals("readInput", (result.left as FunctionNode).functionName)
        assertEquals("b", (result.right as LiteralNode).value)
    }

    @Test
    fun `a call can be the right operand of an operation`() {
        val result = parseExpression11("\"a\" + readInput(\"b\")") as BinaryNode

        assertEquals("+", result.operator.symbol)
        assertEquals("a", (result.left as LiteralNode).value)
        assertEquals("readInput", (result.right as FunctionNode).functionName)
    }

    @Test
    fun `a call without an argument is rejected where it is written`() {
        val exception = assertThrows<ParserException> { parseExpression11("readInput()") }

        assertEquals("readInput needs an argument", exception.message)
        assertEquals(TokenPosition(0, 0), exception.startPosition)
    }

    @Test
    fun `an operator without a right operand is a parser error, not a crash`() {
        assertThrows<ParserException> { parseExpression("1 +") }
    }

    @Test
    fun `println is a statement, so it cannot be used as a value`() {
        val exception = assertThrows<ParserException> { parseExpression("println(5)") }

        assertEquals("println is a statement, not a value", exception.message)
    }
}
