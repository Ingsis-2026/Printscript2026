package interpreter

import ast.AssignationNode
import ast.LiteralKind
import ast.LiteralNode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import token.TokenPosition

/**
 * Reasignación de variables de todo tipo soportado, no sólo Int y String: un booleano y un
 * decimal deben poder reasignarse, y el chequeo de tipos debe seguir rechazando la mezcla.
 */
class AssignmentTypeTests {
    private val position = TokenPosition(0, 0)
    private val printer =
        object : Printer {
            override fun print(message: String) = Unit
        }
    private val reader =
        object : Reader {
            override fun input(message: String): String = ""
        }

    private fun assignation(
        id: String,
        value: String,
        kind: LiteralKind,
    ) = AssignationNode(id, LiteralNode(value, kind, position), position)

    @Test
    fun `a boolean variable can be reassigned to another boolean`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(assignation("flag", "true", LiteralKind.BOOLEAN))

        val result = interpreter.execute(assignation("flag", "false", LiteralKind.BOOLEAN))

        assertEquals(false, result)
        assertEquals(false, interpreter.variables.valueOf("flag"))
    }

    @Test
    fun `a decimal variable can be reassigned to another decimal`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.variables.assign("ratio", 1.5)

        val result = interpreter.execute(assignation("ratio", "2.5", LiteralKind.NUMBER))

        assertEquals(2.5, result)
    }

    @Test
    fun `reassigning a boolean with a string still fails`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(assignation("flag", "true", LiteralKind.BOOLEAN))

        val exception =
            assertThrows<InterpreterException> {
                interpreter.execute(assignation("flag", "texto", LiteralKind.STRING))
            }
        assertEquals("Invalid expression for type boolean", exception.message)
    }

    @Test
    fun `assignment no longer writes debug output to stdout`() {
        val interpreter = Interpreter(printer, reader)
        val outputStream = java.io.ByteArrayOutputStream()
        val original = System.out
        try {
            System.setOut(java.io.PrintStream(outputStream))
            interpreter.execute(assignation("x", "30", LiteralKind.NUMBER))
        } finally {
            System.setOut(original)
        }

        assertEquals("", outputStream.toString().trim())
    }
}
