package parser

import ast.DataType
import ast.DeclarationNode
import ast.FunctionNode
import ast.LiteralNode
import ast.NilNode
import lexer.Lexer
import lexer.TokenMapper
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import token.TokenPosition
import token.TokenType
import kotlin.test.assertEquals

/**
 * La declaración es la sentencia de ejemplo del parser: cada pieza se pide en su orden, y si falta
 * o está fuera de lugar el error apunta al primer token que no encaja.
 */
class DeclarationStatementTest {
    private fun parse(
        source: String,
        version: String = "1.1",
    ) = Parser.forVersion(version).execute(Lexer(TokenMapper(version)).execute(source))

    private fun declaration(source: String) = parse(source).single() as DeclarationNode

    private fun errorOf(source: String) = assertThrows<ParserException> { parse(source) }

    @Test
    fun `a number declaration`() {
        val node = declaration("let x: number = 42;")

        assertEquals("let", node.keyword)
        assertEquals("x", node.id)
        assertEquals(DataType.NUMBER, node.dataType)
        assertEquals("42", (node.expression as LiteralNode).value)
        assertEquals(TokenPosition(0, 4), node.position)
    }

    @Test
    fun `a const boolean declaration in 1,1`() {
        val node = declaration("const flag: boolean = true;")

        assertEquals("const", node.keyword)
        assertEquals(DataType.BOOLEAN, node.dataType)
    }

    @Test
    fun `a declaration without a value carries NilNode`() {
        assertEquals(NilNode, declaration("let y: number;").expression)
    }

    @Test
    fun `a call's result is typed when it runs, so its declared type is not checked here`() {
        val flag = declaration("let flag: boolean = readInput(\"Flag: \");")
        val port = declaration("let port: number = readEnv(\"PORT\");")

        assertEquals("readInput", (flag.expression as FunctionNode).functionName)
        assertEquals("readEnv", (port.expression as FunctionNode).functionName)
    }

    @Test
    fun `a string that reads like an equals sign is the declared value`() {
        val value = declaration("let s: string = \"=\";").expression as LiteralNode

        assertEquals(TokenType.STRINGLITERAL, value.type)
        assertEquals("=", value.value)
    }

    @Test
    fun `a string accepts numbers concatenated to it`() {
        declaration("let s: string = \"total: \" + 3;")
    }

    // --- Cada pieza fuera de lugar falla en el token que apareció en su lugar ---

    @Test
    fun `the name must follow the keyword`() {
        val error = errorOf("let : number = 5;")

        assertEquals("Expected a variable name after 'let' but found ':'", error.message)
        assertEquals(TokenPosition(0, 4), error.startPosition)
    }

    @Test
    fun `the colon must follow the name`() {
        val error = errorOf("let x number = 5;")

        assertEquals("Expected ':' after 'x' but found 'number'", error.message)
        assertEquals(TokenPosition(0, 6), error.startPosition)
    }

    @Test
    fun `the type must follow the colon`() {
        val error = errorOf("let x: = 5;")

        assertEquals("Expected a type after ':' but found '='", error.message)
    }

    @Test
    fun `pieces in the wrong order are rejected, not rearranged`() {
        // Las factories de antes buscaban cada pieza con `find` y aceptaban esto como `let x: number = 5`.
        val error = errorOf("number x let : = 5;")

        assertEquals("No statement starts with 'number'", error.message)
    }

    @Test
    fun `a declaration cannot be the value of another one`() {
        // El ejemplo de la defensa: antes terminaba en "Error in operation", con todo el tramo.
        val error = errorOf("let x: number = let x:number = 2;")

        assertEquals("Expected an expression but found 'let'", error.message)
        assertEquals(TokenPosition(0, 16), error.startPosition)
    }

    @Test
    fun `an equals sign without a value is rejected at the semicolon`() {
        val error = errorOf("let x: number = ;")

        assertEquals("Expected an expression but found ';'", error.message)
        assertEquals(TokenPosition(0, 16), error.startPosition)
    }

    @Test
    fun `a literal of another type is rejected where it is written`() {
        val error = errorOf("let x: number = 1 + \"hi\";")

        assertEquals("declared data type number is inconsistent with the expression", error.message)
        assertEquals(TokenPosition(0, 20), error.startPosition)
    }

    @Test
    fun `the semicolon is required at the top level`() {
        val error = errorOf("let x: number = 5 let y: number = 6;")

        assertEquals("Expected ';' at the end of the statement but found 'let'", error.message)
        assertEquals(TokenPosition(0, 18), error.startPosition)
    }

    @Test
    fun `const is only a keyword from 1,1 on`() {
        val error = assertThrows<ParserException> { parse("const x: number = 1;", version = "1.0") }

        assertEquals("No statement starts with 'const'", error.message)
    }
}
