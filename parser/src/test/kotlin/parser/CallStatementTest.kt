package parser

import ast.FunctionNode
import ast.LiteralNode
import lexer.Lexer
import lexer.TokenMapper
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

/** Una llamada que es la sentencia entera, como `readInput("nombre?");`. */
class CallStatementTest {
    private fun parse(source: String) = Parser.forVersion("1.1").execute(Lexer(TokenMapper("1.1")).execute(source))

    @Test
    fun `a call can be a statement on its own`() {
        val call = parse("readInput(\"name?\");").single() as FunctionNode

        assertEquals("readInput", call.functionName)
        assertEquals("name?", (call.expression as LiteralNode).value)
    }

    @Test
    fun `a call statement needs its semicolon`() {
        val error = assertThrows<ParserException> { parse("readEnv(\"HOME\") readEnv(\"PATH\");") }

        assertEquals("Expected ';' at the end of the statement but found 'readEnv'", error.message)
    }

    @Test
    fun `println is not a call statement`() {
        // Si CallStatement también aceptara println, la gramática lo rechazaría como ambigua.
        assertEquals(1, parse("println(1);").size)
    }
}
