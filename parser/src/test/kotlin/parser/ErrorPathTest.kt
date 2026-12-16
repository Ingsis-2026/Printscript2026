package parser

import lexer.Lexer
import lexer.LexerException
import lexer.TokenMapper
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import token.TokenPosition
import kotlin.test.assertEquals

/**
 * El camino que recorre el código antes de ejecutarse, y dónde puede fallar en cada tramo.
 *
 * 1. Lexer: un carácter que la versión no tiene.
 * 2. Grammar.parseStatement: ninguna sentencia empieza con ese token.
 * 3. Dentro de la sentencia: [TokenCursor.expect] no encuentra la pieza que sigue.
 * 4. ExpressionParser: falta un operando o sobra un token.
 * 5. El final de la sentencia: [TokenCursor.endStatement] no encuentra el `;`.
 *
 * En todos los casos el error apunta a un solo token: el primero que no encaja.
 */
class ErrorPathTest {
    private val version = "1.1"

    private fun parse(source: String) = Parser.forVersion(version).execute(Lexer(TokenMapper(version)).execute(source))

    private fun parserError(source: String) = assertThrows<ParserException> { parse(source) }

    @Test
    fun `1, the lexer rejects a character the version does not have`() {
        val error = assertThrows<LexerException> { parse("let x: number = 5 % 2;") }

        assertEquals(TokenPosition(0, 18), error.startPosition)
    }

    @Test
    fun `2, no statement starts with a bare value`() {
        val error = parserError("42;")

        assertEquals("No statement starts with '42'", error.message)
        assertEquals(TokenPosition(0, 0), error.startPosition)
    }

    @Test
    fun `2, a closing brace outside any block`() {
        val error = parserError("let x: number = 5; }")

        assertEquals("se encontró un \"}\" que no cierra ningún bloque", error.message)
        assertEquals(TokenPosition(0, 19), error.startPosition)
    }

    @Test
    fun `2, an else without its if starts no statement`() {
        // Antes un segundo `else` se aceptaba y su bloque se perdía en silencio.
        val error = parserError("if (a) { } else { } else { }")

        assertEquals("No statement starts with 'else'", error.message)
        assertEquals(TokenPosition(0, 20), error.startPosition)
    }

    @Test
    fun `3, a missing piece is reported at the token found instead`() {
        val error = parserError("let x number = 5;")

        assertEquals("Expected ':' after 'x' but found 'number'", error.message)
        assertEquals(TokenPosition(0, 6), error.startPosition)
    }

    @Test
    fun `3, a block that never closes is reported at its opening brace`() {
        val error = parserError("if (a) {\nprintln(1);")

        assertEquals("Expected '}' to close this block but the code ended", error.message)
        assertEquals(TokenPosition(0, 7), error.startPosition)
    }

    @Test
    fun `4, an operator without its right operand`() {
        val error = parserError("println(5 + );")

        assertEquals("Expected an expression but found ')'", error.message)
        assertEquals(TokenPosition(0, 12), error.startPosition)
    }

    @Test
    fun `4, a parenthesis that never closes`() {
        val error = parserError("let x: number = (5 + 3;")

        assertEquals("Expected ')' but found ';'", error.message)
        assertEquals(TokenPosition(0, 22), error.startPosition)
    }

    @Test
    fun `5, two values without an operator between them`() {
        val error = parserError("let x: number = 5 5;")

        assertEquals("Expected ';' at the end of the statement but found '5'", error.message)
        assertEquals(TokenPosition(0, 18), error.startPosition)
    }

    @Test
    fun `5, the code ends before the semicolon`() {
        val error = parserError("println(5)")

        assertEquals("Expected ';' at the end of the statement but the code ended", error.message)
        assertEquals(TokenPosition(0, 10), error.startPosition)
    }

    @Test
    fun `an empty source has no statements`() {
        val error = assertThrows<ParserException> { Parser.forVersion(version).execute(emptySequence()).toList() }

        assertEquals("Error: No valid code.", error.message)
    }
}
