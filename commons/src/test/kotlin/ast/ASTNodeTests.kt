import ast.AssignationNode
import ast.BinaryNode
import ast.BlockNode
import ast.ConditionalNode
import ast.DataType
import ast.DeclarationNode
import ast.FunctionNode
import ast.LiteralKind
import ast.LiteralNode
import ast.NilNode
import ast.Operator
import ast.PrintNode
import org.junit.jupiter.api.Test
import token.TokenPosition
import kotlin.test.assertEquals

class ASTNodeTests {
    @Test
    fun `test 001 literal node`() {
        val tokenPosition = TokenPosition(1, 1)
        val literalNode = LiteralNode("5", LiteralKind.NUMBER, tokenPosition)

        assertEquals("5", literalNode.value)
        assertEquals(LiteralKind.NUMBER, literalNode.kind)
        assertEquals(tokenPosition, literalNode.position)
    }

    @Test
    fun `test 002 binary node`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, TokenPosition(1, 1))
        val right = LiteralNode("20", LiteralKind.NUMBER, TokenPosition(1, 2))
        val operator = Operator.PLUS
        val binaryNode = BinaryNode(left, right, operator, TokenPosition(1, 3))

        assertEquals(left, binaryNode.left)
        assertEquals(right, binaryNode.right)
        assertEquals(operator, binaryNode.operator)
        assertEquals(TokenPosition(1, 3), binaryNode.position)
    }

    @Test
    fun `test 003 print node`() {
        val expr = LiteralNode("Hello, World!", LiteralKind.STRING, TokenPosition(1, 1))
        val printNode = PrintNode(expr, TokenPosition(1, 5))

        assertEquals(expr, printNode.expression)
        assertEquals(TokenPosition(1, 5), printNode.position)
    }

    @Test
    fun `test 004 declaration node`() {
        val expr = LiteralNode("10", LiteralKind.NUMBER, TokenPosition(1, 5))
        val declNode =
            DeclarationNode(
                "let",
                "x",
                DataType.NUMBER,
                expr,
                TokenPosition(1, 1),
            )

        assertEquals("let", declNode.keyword)
        assertEquals("x", declNode.id)
        assertEquals(DataType.NUMBER, declNode.dataType)
        assertEquals(expr, declNode.expression)
        assertEquals(TokenPosition(1, 1), declNode.position)
    }

    @Test
    fun `test 005 assignation node`() {
        val expr = LiteralNode("15", LiteralKind.NUMBER, TokenPosition(1, 5))
        val assignNode =
            AssignationNode(
                "y",
                expr,
                TokenPosition(1, 2),
            )

        assertEquals("y", assignNode.id)
        assertEquals(expr, assignNode.expression)
        assertEquals(TokenPosition(1, 2), assignNode.position)
    }

    @Test
    fun `test 006 block node`() {
        val expr1 = LiteralNode("x", LiteralKind.IDENTIFIER, TokenPosition(1, 1))
        val expr2 = LiteralNode("y", LiteralKind.IDENTIFIER, TokenPosition(1, 2))
        val blockNode = BlockNode(listOf(expr1, expr2), TokenPosition(1, 3))

        assertEquals(2, blockNode.nodes.size)
        assertEquals(expr1, blockNode.nodes[0])
        assertEquals(expr2, blockNode.nodes[1])
        assertEquals(TokenPosition(1, 3), blockNode.position)
    }

    @Test
    fun `test 007 conditional node with else block`() {
        val condition = LiteralNode("true", LiteralKind.BOOLEAN, TokenPosition(1, 1))
        val thenBlock = LiteralNode("1", LiteralKind.NUMBER, TokenPosition(1, 2))
        val elseBlock = LiteralNode("0", LiteralKind.NUMBER, TokenPosition(1, 3))
        val conditionalNode = ConditionalNode(condition, thenBlock, elseBlock, TokenPosition(1, 4))

        assertEquals(condition, conditionalNode.condition)
        assertEquals(thenBlock, conditionalNode.thenBlock)
        assertEquals(elseBlock, conditionalNode.elseBlock)
        assertEquals(TokenPosition(1, 4), conditionalNode.position)
    }

    @Test
    fun `test 008 conditional node without else block`() {
        val condition = LiteralNode("false", LiteralKind.BOOLEAN, TokenPosition(1, 1))
        val thenBlock = LiteralNode("0", LiteralKind.NUMBER, TokenPosition(1, 2))
        val conditionalNode = ConditionalNode(condition, thenBlock, position = TokenPosition(1, 4))

        assertEquals(condition, conditionalNode.condition)
        assertEquals(thenBlock, conditionalNode.thenBlock)
        assertEquals(NilNode, conditionalNode.elseBlock)
        assertEquals(TokenPosition(1, 4), conditionalNode.position)
    }

    @Test
    fun `test 009 function node`() {
        val expr = LiteralNode("5", LiteralKind.NUMBER, TokenPosition(1, 5))
        val functionNode =
            FunctionNode(
                "myFunction",
                expr,
                TokenPosition(1, 1),
            )

        assertEquals("myFunction", functionNode.functionName)
        assertEquals(expr, functionNode.expression)
        assertEquals(TokenPosition(1, 1), functionNode.position)
    }

    @Test
    fun `test 010 nil node`() {
        val nilNode = NilNode
        assertEquals(TokenPosition(0, 0), nilNode.position)
    }
}
