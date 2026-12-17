package interpreter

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
import interpreter.evaluators.NodeEvaluator
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import token.TokenPosition
import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.util.Scanner
import kotlin.test.assertNull

class InterpreterTests {
    private val printer: Printer =
        object : Printer {
            override fun print(message: String) {
                println(message)
            }
        }
    private val reader: Reader =
        object : Reader {
            override fun input(message: String): String {
                val scanner = Scanner(System.`in`)
                return scanner.nextLine()
            }
        }
    private val position = TokenPosition(1, 1)

    @Test
    fun `test number literal evaluation`() {
        val node = LiteralNode("42", LiteralKind.NUMBER, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals(42, result)
    }

    @Test
    fun `test string literal evaluation`() {
        val node = LiteralNode("Hello, world!", LiteralKind.STRING, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals("Hello, world!", result)
    }

    @Test
    fun testAssignment() {
        val expression = LiteralNode("42", LiteralKind.NUMBER, position)
        val node = AssignationNode("x", expression, position)
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(node)
        assertEquals(42, interpreter.variables.valueOf("x"))
    }

    @Test
    fun testDeclaration() {
        val expression = LiteralNode("42", LiteralKind.NUMBER, position)
        val node = DeclarationNode("let", "x", DataType.NUMBER, expression, position)
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(node)
        assertEquals(42, interpreter.variables.valueOf("x"))
    }

    @Test
    fun `test print concatenation hello world 1`() {
        val left = LiteralNode("HelloWorld", LiteralKind.STRING, position)
        val right = LiteralNode("1", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val printNode = PrintNode(node, position)
        val interpreter = Interpreter(printer, reader)

        // Redirect output stream to capture print statements
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        interpreter.execute(printNode)
        assertEquals("HelloWorld1", outputStream.toString().trim())
    }

    @Test
    fun `test boolean literal evaluation`() {
        val trueNode = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val falseNode = LiteralNode("false", LiteralKind.BOOLEAN, position)
        val interpreter = Interpreter(printer, reader)
        assertEquals(true, interpreter.execute(trueNode))
        assertEquals(false, interpreter.execute(falseNode))
    }

    @Test
    fun `test addition of integers`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals(15, result)
    }

    @Test
    fun `test addition of integer and text`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.STRING, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals("105", result)
    }

    @Test
    fun `test addition of integer and text2`() {
        val left = LiteralNode("10", LiteralKind.STRING, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals("105", result)
    }

    @Test
    fun `test string concatenation`() {
        val left = LiteralNode("Hello", LiteralKind.STRING, position)
        val right = LiteralNode("World", LiteralKind.STRING, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals("HelloWorld", result)
    }

    @Test
    fun `test subtraction of integers`() {
        val left = LiteralNode("15", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS // Create a token for "-"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals(10, result)
    }

    @Test
    fun `test multiplication of integers`() {
        val left = LiteralNode("3", LiteralKind.NUMBER, position)
        val right = LiteralNode("4", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES // Create a token for "*"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals(12, result)
    }

    @Test
    fun `test division of integers`() {
        val left = LiteralNode("20", LiteralKind.NUMBER, position)
        val right = LiteralNode("4", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE // Create a token for "/"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        val result = interpreter.execute(node)
        assertEquals(5, result)
    }

    @Test
    fun `test division by zero`() {
        val left = LiteralNode("20", LiteralKind.NUMBER, position)
        val right = LiteralNode("0", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE // Create a token for "/"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test variable assignment`() {
        val expression = LiteralNode("42", LiteralKind.NUMBER, position)
        val node = AssignationNode("x", expression, position)
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(node)
        assertEquals(42, interpreter.variables.valueOf("x"))
    }

    @Test
    fun `test print node`() {
        val expression = LiteralNode("Hello, world!", LiteralKind.STRING, position)
        val node = PrintNode(expression, position)
        val interpreter = Interpreter(printer, reader)

        // Redirect output stream to capture print statements
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        interpreter.execute(node)
        assertEquals("Hello, world!", outputStream.toString().trim())
    }

    @Test
    fun `test block execution`() {
        val expr1 = LiteralNode("Hello", LiteralKind.STRING, position)
        val expr2 = LiteralNode("World", LiteralKind.STRING, position)
        val node = BlockNode(listOf(expr1, expr2), position)
        val interpreter = Interpreter(printer, reader)
        assertEquals("World", interpreter.execute(node))
    }

    @Test
    fun `test conditional node true`() {
        val condition = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val thenBlock = PrintNode(LiteralNode("Condition is true", LiteralKind.STRING, position), position)
        val elseBlock = PrintNode(LiteralNode("Condition is false", LiteralKind.STRING, position), position)
        val node = ConditionalNode(condition, thenBlock, elseBlock, position)
        val interpreter = Interpreter(printer, reader)

        // Redirect output stream to capture print statements
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        interpreter.execute(node)
        assertEquals("Condition is true", outputStream.toString().trim())
    }

    @Test
    fun `test conditional node false`() {
        val condition = LiteralNode("false", LiteralKind.BOOLEAN, position)
        val thenBlock = PrintNode(LiteralNode("Condition is true", LiteralKind.STRING, position), position)
        val elseBlock = PrintNode(LiteralNode("Condition is false", LiteralKind.STRING, position), position)
        val node = ConditionalNode(condition, thenBlock, elseBlock, position)
        val interpreter = Interpreter(printer, reader)

        // Redirect output stream to capture print statements
        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        interpreter.execute(node)
        assertEquals("Condition is false", outputStream.toString().trim())
    }

    @Test
    fun `test undefined variable exception`() {
        val node = LiteralNode("undefinedVariable", LiteralKind.IDENTIFIER, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test greater than operator`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.GREATER // Create a token for ">"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)

        // Assuming the result is a Boolean, we expect "10 > 5" to be true
        assertEquals(true, result)
    }

    @Test
    fun `test less than operator`() {
        val left = LiteralNode("5", LiteralKind.NUMBER, position)
        val right = LiteralNode("10", LiteralKind.NUMBER, position)
        val operator = Operator.LESS // Create a token for "<"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)

        // Assuming the result is a Boolean, we expect "5 < 10" to be true
        assertEquals(true, result)
    }

    @Test
    fun `test supported operator exception`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS // Use a supported operator
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertDoesNotThrow {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test greater than exception`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val operator = Operator.GREATER
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(node)
            }
        assertTrue(
            exception.message!!.contains("Unsupported operands for >"),
            "debe rechazarlo la comparación, no el literal: ${exception.message}",
        )
    }

    @Test
    fun `test less than exception`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val operator = Operator.LESS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(node)
            }
        assertTrue(
            exception.message!!.contains("Unsupported operands for <"),
            "debe rechazarlo la comparación, no el literal: ${exception.message}",
        )
    }

    @Test
    fun `println is a statement, not a function the interpreter calls`() {
        val expression = LiteralNode("Hello, world!", LiteralKind.STRING, position)
        val node = FunctionNode("println", expression, position)
        val interpreter = Interpreter(printer, reader)

        val exception = assertThrows(InterpreterException::class.java) { interpreter.execute(node) }

        assertEquals("Unsupported function: println", exception.message)
    }

    @Test
    fun `test declaration node`() {
        val expression = LiteralNode("42", LiteralKind.NUMBER, position)
        val node = DeclarationNode("let", "x", DataType.NUMBER, expression, position)
        val interpreter = Interpreter(printer, reader)
        interpreter.execute(node)
        assertEquals(42, interpreter.variables.valueOf("x"))
    }

    @Test
    fun `test programmatic script execution`() {
        val interpreter = Interpreter(printer, reader)

        // Asignación
        val assignNode =
            AssignationNode("x", LiteralNode("10", LiteralKind.NUMBER, position), position)
        interpreter.execute(assignNode)

        // Suma
        val additionNode =
            BinaryNode(
                LiteralNode("x", LiteralKind.IDENTIFIER, position),
                LiteralNode("5", LiteralKind.NUMBER, position),
                Operator.PLUS,
                position,
            )
        val result = interpreter.execute(additionNode)

        // Verificar
        assertEquals(15, result)
        assertEquals(10, interpreter.variables.valueOf("x")) // Verificar que 'x' sigue siendo 10
    }

    @Test
    fun `test programmatic block execution`() {
        val interpreter = Interpreter(printer, reader)

        val expr1 =
            AssignationNode("a", LiteralNode("5", LiteralKind.NUMBER, position), position)
        val expr2 =
            AssignationNode("b", LiteralNode("10", LiteralKind.NUMBER, position), position)
        val sumNode =
            BinaryNode(
                LiteralNode("a", LiteralKind.IDENTIFIER, position),
                LiteralNode("b", LiteralKind.IDENTIFIER, position),
                Operator.PLUS,
                position,
            )

        val block = BlockNode(listOf(expr1, expr2, sumNode), position)
        val result = interpreter.execute(block)

        assertEquals(15, result)
    }

    @Test
    fun `println prints its expression and produces no value`() {
        val printed = mutableListOf<String>()
        val recordingPrinter =
            object : Printer {
                override fun print(message: String) {
                    printed.add(message)
                }
            }
        val interpreter = Interpreter(recordingPrinter, reader)
        val sum =
            BinaryNode(
                LiteralNode("x", LiteralKind.IDENTIFIER, position),
                LiteralNode("5", LiteralKind.NUMBER, position),
                Operator.PLUS,
                position,
            )
        interpreter.variables.assign("x", 10)

        val result = interpreter.execute(PrintNode(sum, position))

        assertEquals(listOf("15"), printed)
        assertNull(result)
    }

    @Test
    fun `test programmatic script with multiple statements`() {
        val interpreter = Interpreter(printer, reader)

        // Declarar varias variables
        interpreter.execute(
            AssignationNode(
                "x",
                LiteralNode("10", LiteralKind.NUMBER, position),
                position,
            ),
        )
        interpreter.execute(
            AssignationNode(
                "y",
                LiteralNode("20", LiteralKind.NUMBER, position),
                position,
            ),
        )

        // Sumar y asignar a otra variable
        val sumNode =
            BinaryNode(
                LiteralNode("x", LiteralKind.IDENTIFIER, position),
                LiteralNode("y", LiteralKind.IDENTIFIER, position),
                Operator.PLUS,
                position,
            )
        interpreter.execute(AssignationNode("z", sumNode, position))

        // Verificar que las variables están correctamente asignadas
        assertEquals(10, interpreter.variables.valueOf("x"))
        assertEquals(20, interpreter.variables.valueOf("y"))
        assertEquals(30, interpreter.variables.valueOf("z"))
    }

    @Test
    fun `test concatenation of StringNumber and Number`() {
        val left = LiteralNode("2", LiteralKind.STRING, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS // Create a token for "+"
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)
        assertEquals("25", interpreter.execute(node))
    }

    @Test
    fun `test readEnv with undefined environment variable`() {
        val interpreter = Interpreter(printer, reader)
        val envVariable = "BEST_FOOTBALL_CLUB"
        val node = FunctionNode("readEnv", LiteralNode(envVariable, LiteralKind.STRING, position), position)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    // El tipo de un valor leído de afuera lo fija su destino, no el texto que llegó: "5"
    // asignado a una variable "string" es el string "5", no el número 5.

    @Test
    fun `an external input is read as the type its destination declares`() {
        assertEquals("5", ExternalInput("5", "readInput").asType(DataType.STRING))
        assertEquals(5, ExternalInput("5", "readInput").asType(DataType.NUMBER))
        assertEquals(123.45, ExternalInput("123.45", "readInput").asType(DataType.NUMBER))
        assertEquals(true, ExternalInput("true", "readInput").asType(DataType.BOOLEAN))
        assertEquals("true", ExternalInput("true", "readInput").asType(DataType.STRING))
    }

    @Test
    fun `an external input that does not match the expected type fails`() {
        val exception =
            assertThrows(RuntimeException::class.java) {
                ExternalInput("Hola", "readInput").asType(DataType.BOOLEAN)
            }

        assertEquals("readInput devolvió \"Hola\", que no puede interpretarse como boolean", exception.message)
        assertThrows(RuntimeException::class.java) { ExternalInput("Hola", "readEnv").asType(DataType.NUMBER) }
    }

    @Test
    fun `test addition of two integers`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(15, result)
    }

    @Test
    fun `test addition of two strings`() {
        val left = LiteralNode("Hello", LiteralKind.STRING, position)
        val right = LiteralNode(" World", LiteralKind.STRING, position)
        val operator = Operator.PLUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals("Hello World", result)
    }

    @Test
    fun `test addition of integer and string`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode(" apples", LiteralKind.STRING, position)
        val operator = Operator.PLUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals("10 apples", result)
    }

    @Test
    fun `test addition of string and integer`() {
        val left = LiteralNode("Count: ", LiteralKind.STRING, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals("Count: 5", result)
    }

    @Test
    fun `test addition of two doubles`() {
        val left = LiteralNode("3.14", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.71", LiteralKind.NUMBER, position)
        val operator = Operator.PLUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5.85, result)
    }

    @Test
    fun `test subtraction of two integers`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5, result)
    }

    @Test
    fun `test subtraction of two decimals`() {
        val left = LiteralNode("10.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("5.2", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5.3, result)
    }

    @Test
    fun `test subtraction of int and decimal`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(7.5, result)
    }

    @Test
    fun `test subtraction of decimal and int`() {
        val left = LiteralNode("10.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5.5, result)
    }

    @Test
    fun `test subtraction of two doubles`() {
        val left = LiteralNode("10.75", LiteralKind.NUMBER, position)
        val right = LiteralNode("3.25", LiteralKind.NUMBER, position)
        val operator = Operator.MINUS
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(7.5, result)
    }

    @Test
    fun `test multiplication of two integers`() {
        val left = LiteralNode("6", LiteralKind.NUMBER, position)
        val right = LiteralNode("7", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(42, result)
    }

    @Test
    fun `test multiplication of two decimals`() {
        val left = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("3.5", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(8.75, result)
    }

    @Test
    fun `test multiplication of integer and decimal`() {
        val left = LiteralNode("4", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(10.0, result)
    }

    @Test
    fun `test multiplication of decimal and integer`() {
        val left = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("4", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(10.0, result)
    }

    @Test
    fun `test multiplication of two doubles`() {
        val left = LiteralNode("3.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.0", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(7.0, result)
    }

    @Test
    fun `test multiplication of integer and double`() {
        val left = LiteralNode("4", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(10.0, result)
    }

    @Test
    fun `test multiplication of double and integer`() {
        val left = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("4", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(10.0, result)
    }

    @Test
    fun `test multiplication of string with integer throws exception`() {
        val left = LiteralNode("Hello", LiteralKind.STRING, position)
        val right = LiteralNode("4", LiteralKind.NUMBER, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test multiplication of integer with string throws exception`() {
        val left = LiteralNode("4", LiteralKind.NUMBER, position)
        val right = LiteralNode("Hello", LiteralKind.STRING, position)
        val operator = Operator.TIMES
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test division of two integers`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("2", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5, result)
    }

    @Test
    fun `test division of two decimals`() {
        val left = LiteralNode("7.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("2.5", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(3.0, result)
    }

    @Test
    fun `test division of integer by decimal`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("4.0", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(2.5, result)
    }

    @Test
    fun `test division of decimal by integer`() {
        val left = LiteralNode("7.5", LiteralKind.NUMBER, position)
        val right = LiteralNode("3", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(2.5, result)
    }

    @Test
    fun `test division of two doubles`() {
        val left = LiteralNode("9.0", LiteralKind.NUMBER, position)
        val right = LiteralNode("3.0", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(3.0, result)
    }

    @Test
    fun `test division of integer by double`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("4.0", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(2.5, result)
    }

    @Test
    fun `test division of double by integer`() {
        val left = LiteralNode("10.0", LiteralKind.NUMBER, position)
        val right = LiteralNode("2", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)
        assertEquals(5.0, result)
    }

    @Test
    fun `test division by zero throws exception`() {
        val left = LiteralNode("10", LiteralKind.NUMBER, position)
        val right = LiteralNode("0", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test division of string with number throws exception`() {
        val left = LiteralNode("Hello", LiteralKind.STRING, position)
        val right = LiteralNode("5", LiteralKind.NUMBER, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test division of number with string throws exception`() {
        val left = LiteralNode("5", LiteralKind.NUMBER, position)
        val right = LiteralNode("Hello", LiteralKind.STRING, position)
        val operator = Operator.DIVIDE
        val node = BinaryNode(left, right, operator, position)
        val interpreter = Interpreter(printer, reader)

        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test assignment of integer variable`() {
        val expression = LiteralNode("10", LiteralKind.NUMBER, position)
        val node = AssignationNode("x", expression, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)

        assertEquals(10, interpreter.variables.valueOf("x"))
        assertEquals(10, result)
    }

    @Test
    fun `test assignment of string variable`() {
        val expression = LiteralNode("Hello", LiteralKind.STRING, position)
        val node = AssignationNode("greeting", expression, position)
        val interpreter = Interpreter(printer, reader)

        val result = interpreter.execute(node)

        assertEquals("Hello", interpreter.variables.valueOf("greeting"))
        assertEquals("Hello", result)
    }

    @Test
    fun `test reassignment of variable with same type`() {
        val interpreter = Interpreter(printer, reader)

        // Primera asignación
        val initialExpression = LiteralNode("42", LiteralKind.NUMBER, position)
        val initialNode = AssignationNode("numberVar", initialExpression, position)
        interpreter.execute(initialNode)

        // Reasignación con el mismo tipo
        val newExpression = LiteralNode("100", LiteralKind.NUMBER, position)
        val newNode = AssignationNode("numberVar", newExpression, position)
        val result = interpreter.execute(newNode)

        assertEquals(100, interpreter.variables.valueOf("numberVar"))
        assertEquals(100, result)
    }

    @Test
    fun `test reassignment of variable with different type throws exception`() {
        val interpreter = Interpreter(printer, reader)

        // Asignación inicial de entero
        val initialExpression = LiteralNode("42", LiteralKind.NUMBER, position)
        val initialNode = AssignationNode("varTest", initialExpression, position)
        interpreter.execute(initialNode)

        // Intento de reasignar con un string
        val newExpression = LiteralNode("New Value", LiteralKind.STRING, position)
        val newNode = AssignationNode("varTest", newExpression, position)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(newNode)
            }
        assertEquals("Invalid expression for type number", exception.message)
    }

    @Test
    fun `test assignment to const variable throws exception`() {
        val interpreter = Interpreter(printer, reader)

        // Asignación inicial de una constante
        interpreter.variables.declare("constVar", Declaration("const", DataType.STRING))
        interpreter.variables.assign("constVar", "FixedValue")

        // Intento de reasignar una constante
        val newExpression = LiteralNode("New Value", LiteralKind.STRING, position)
        val newNode = AssignationNode("constVar", newExpression, position)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(newNode)
            }
        assertEquals("No es posible reasignar una variable de tipo const", exception.message)
    }

    @Test
    fun `test valid readInput with string argument`() {
        val expression = LiteralNode("Enter your name: ", LiteralKind.STRING, position)
        val node = FunctionNode("readInput", expression, position)

        // Simulamos la interacción con el reader
        val interpreter =
            Interpreter(
                printer,
                object : Reader {
                    override fun input(message: String): String = "John Doe"
                },
            )

        val result = interpreter.execute(node)

        // La llamada devuelve el texto crudo: recién su destino decide de qué tipo es.
        assertEquals(ExternalInput("John Doe", "readInput"), result)
    }

    @Test
    fun `test readInput throws exception for non-string argument`() {
        val expression = LiteralNode("42", LiteralKind.NUMBER, position)
        val node = FunctionNode("readInput", expression, position)
        val interpreter = Interpreter(printer, reader)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(node)
            }

        assertEquals("El argumento de readInput debe ser String", exception.message)
    }

    @Test
    fun `an argument that is an expression is evaluated before the call`() {
        val expression =
            BinaryNode(
                LiteralNode("Enter your age: ", LiteralKind.STRING, position),
                LiteralNode("5", LiteralKind.NUMBER, position),
                Operator.PLUS,
                position,
            )
        val prompts = mutableListOf<String>()
        val recordingPrinter =
            object : Printer {
                override fun print(message: String) {
                    prompts.add(message)
                }
            }
        val answer =
            object : Reader {
                override fun input(message: String): String = "30"
            }
        val node = FunctionNode("readInput", expression, position)
        val interpreter = Interpreter(recordingPrinter, answer)

        interpreter.execute(node)

        assertEquals(listOf("Enter your age: 5"), prompts)
    }

    @Test
    fun `test readInput prints the argument message`() {
        val expression = LiteralNode("Enter a value: ", LiteralKind.STRING, position)
        val node = FunctionNode("readInput", expression, position)

        val outputStream = ByteArrayOutputStream()
        System.setOut(PrintStream(outputStream))

        // Simulamos la interacción con el reader
        val interpreter =
            Interpreter(
                printer,
                object : Reader {
                    override fun input(message: String): String = "User input"
                },
            )

        interpreter.execute(node)

        val output = outputStream.toString().trim()
        assertTrue(output.contains("Enter a value:")) // Verifica que el mensaje se imprime
    }

    @Test
    fun `test NilNode returns null`() {
        // Crea un NilNode
        val nilNode = NilNode

        // Instancia el intérprete
        val interpreter = Interpreter(printer, reader)

        // Ejecuta el NilNode y verifica que el resultado es null
        val result = interpreter.execute(nilNode)
        assertNull(result, "NilNode should return null")
    }

    @Test
    fun `test interpreter version 1_0 throws on conditional`() {
        val version10Interpreter = Interpreter.forVersion("1.0", printer, reader)
        val condition = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val thenBlock = PrintNode(LiteralNode("Condition is true", LiteralKind.STRING, position), position)
        val elseBlock = PrintNode(LiteralNode("Condition is false", LiteralKind.STRING, position), position)
        val node = ConditionalNode(condition, thenBlock, elseBlock, position)

        assertThrows(RuntimeException::class.java) {
            version10Interpreter.execute(node)
        }
    }

    @Test
    fun `test custom node evaluator plugin`() {
        val customEvaluator =
            object : NodeEvaluator<NilNode> {
                override val nodeType = NilNode::class

                override fun evaluate(
                    node: NilNode,
                    interpreter: Interpreter,
                ): Any = "Custom Nil Evaluated!"
            }

        val interpreter = Interpreter(printer, reader, listOf(customEvaluator))
        val result = interpreter.execute(NilNode)
        assertEquals("Custom Nil Evaluated!", result)
    }

    @Test
    fun `test interpreter factory versions`() {
        val i10 = Interpreter.forVersion("1.0", printer, reader)
        val i11 = Interpreter.forVersion("1.1", printer, reader)
        assertEquals(true, i10.variables.isEmpty())
        assertEquals(true, i11.variables.isEmpty())
        assertThrows(IllegalArgumentException::class.java) {
            Interpreter.forVersion("9.9", printer, reader)
        }
    }

    @Test
    fun `test declaration with nil node`() {
        val interpreter = Interpreter(printer, reader)
        val node =
            DeclarationNode(
                "let",
                "uninit",
                DataType.NUMBER,
                NilNode,
                position,
            )
        interpreter.execute(node)
        assertTrue(interpreter.variables.isDeclared("uninit"))
        assertNull(interpreter.variables.valueOf("uninit"))
    }

    @Test
    fun `test readInput function`() {
        val testReader =
            object : Reader {
                override fun input(message: String): String = "100"
            }
        val interpreter = Interpreter(printer, testReader)
        val arg = LiteralNode("Enter number: ", LiteralKind.STRING, position)
        val node = FunctionNode("readInput", arg, position)
        val result = interpreter.execute(node) as ExternalInput

        // Un "100" tipeado no es un número por sí solo: lo es si su destino lo declara así.
        assertEquals(100, result.asType(DataType.NUMBER))
        assertEquals("100", result.asType(DataType.STRING))
    }

    @Test
    fun `test readInput with invalid argument throws`() {
        val interpreter = Interpreter(printer, reader)
        val arg = NilNode
        val node = FunctionNode("readInput", arg, position)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test readEnv with invalid argument throws`() {
        val interpreter = Interpreter(printer, reader)
        val arg = NilNode
        val node = FunctionNode("readEnv", arg, position)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test unsupported node type throws`() {
        val interpreter = Interpreter(printer, reader, emptyList())
        val node = LiteralNode("test", LiteralKind.STRING, position)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node)
        }
    }

    @Test
    fun `test conditional false without else block returns null`() {
        val interpreter = Interpreter(printer, reader)
        val condition = LiteralNode("false", LiteralKind.BOOLEAN, position)
        val thenBlock = PrintNode(LiteralNode("should not run", LiteralKind.STRING, position), position)
        val node = ConditionalNode(condition, thenBlock, position = position)
        val result = interpreter.execute(node)
        assertNull(result)
    }

    @Test
    fun `test already declared variable throws`() {
        val interpreter = Interpreter(printer, reader)
        val expr = LiteralNode("1", LiteralKind.NUMBER, position)
        val node1 = DeclarationNode("let", "dupVar", DataType.NUMBER, expr, position)
        val node2 = DeclarationNode("let", "dupVar", DataType.NUMBER, expr, position)
        interpreter.execute(node1)
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(node2)
        }
    }

    @Test
    fun `test reassign const variable throws`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.variables.declare("c", Declaration("const", DataType.NUMBER))
        interpreter.variables.assign("c", 10)
        val assignNode =
            AssignationNode(
                "c",
                LiteralNode("20", LiteralKind.NUMBER, position),
                position,
            )
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(assignNode)
        }
    }

    @Test
    fun `test reassign variable wrong type throws`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.variables.assign("x", 10)
        val assignNode =
            AssignationNode(
                "x",
                LiteralNode("hello", LiteralKind.STRING, position),
                position,
            )
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(assignNode)
        }
    }

    @Test
    fun `test reassign string variable with number throws`() {
        val interpreter = Interpreter(printer, reader)
        interpreter.variables.assign("str", "hello")
        val assignNode =
            AssignationNode(
                "str",
                LiteralNode("42", LiteralKind.NUMBER, position),
                position,
            )
        assertThrows(RuntimeException::class.java) {
            interpreter.execute(assignNode)
        }
    }

    @Test
    fun `test binary operations with unsupported operands`() {
        val interpreter = Interpreter(printer, reader)
        val left = LiteralNode("true", LiteralKind.BOOLEAN, position)
        val right = LiteralNode("false", LiteralKind.BOOLEAN, position)
        val addNode = BinaryNode(left, right, Operator.PLUS, position)
        val subNode = BinaryNode(left, right, Operator.MINUS, position)
        assertThrows(RuntimeException::class.java) { interpreter.execute(addNode) }
        assertThrows(RuntimeException::class.java) { interpreter.execute(subNode) }
    }

    @Test
    fun `test unknown function name is rejected`() {
        val interpreter = Interpreter(printer, reader)
        val expr = LiteralNode("hello", LiteralKind.STRING, position)
        val funcNode = FunctionNode("myCustomFunction", expr, position)

        val exception =
            assertThrows(RuntimeException::class.java) {
                interpreter.execute(funcNode)
            }

        assertEquals("Unsupported function: myCustomFunction", exception.message)
    }
}
