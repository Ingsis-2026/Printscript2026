package interpreter

import lexer.Lexer
import lexer.TokenMapper
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import parser.Parser
import parser.ParserException
import java.util.Scanner

class ProgramTest {
    private val reader: Reader =
        object : Reader {
            override fun input(message: String): String {
                val scanner = Scanner(System.`in`)
                return scanner.nextLine()
            }
        }

    private fun runProgram(
        input: String,
        version: String = "1.0",
    ): String {
        val outputs = mutableListOf<String>()
        val testPrinter =
            object : Printer {
                override fun print(message: String) {
                    outputs.add(message)
                }
            }
        val tokenMapper = TokenMapper(version)
        val lexer = Lexer(tokenMapper)
        val tokens = lexer.execute(input)

        val parser = Parser.forVersion(version)
        val astNodes = parser.execute(tokens)

        val interpreter = Interpreter.forVersion(version, testPrinter, reader)
        for (node in astNodes) {
            interpreter.execute(node)
        }

        return outputs.joinToString("\n")
    }

    @Test
    fun `test lexer, parser, and interpreter with arithmetic`() {
        val input =
            """
            let x : number = 42;
            let y : number = 10;
            println(x + y);
            """.trimIndent()

        val output = runProgram(input, "1.0")
        assertEquals("52", output)
    }

    @Test
    fun `test string concatenation e2e`() {
        val input =
            """
            let greeting : string = "Hello, ";
            let name : string = "World!";
            println(greeting + name);
            """.trimIndent()

        val output = runProgram(input, "1.0")
        assertEquals("Hello, World!", output)
    }

    @Test
    fun `test string and number concatenation e2e`() {
        val input =
            """
            let score : number = 100;
            let message : string = "Score: " + score;
            println(message);
            """.trimIndent()

        val output = runProgram(input, "1.0")
        assertEquals("Score: 100", output)
    }

    @Test
    fun `chains of the same level are evaluated left to right`() {
        val input =
            """
            println(10 - 2 - 3);
            println(8 / 2 / 2);
            """.trimIndent()

        assertEquals("5\n2", runProgram(input, "1.0"))
    }

    @Test
    fun `plus adds and concatenates in reading order`() {
        val input =
            """
            println(1 + 2 + "a");
            println("a" + 1 + 2);
            """.trimIndent()

        assertEquals("3a\na12", runProgram(input, "1.0"))
    }

    @Test
    fun `test variable reassignment e2e`() {
        val input =
            """
            let counter : number = 1;
            counter = counter + 5;
            counter = counter * 2;
            println(counter);
            """.trimIndent()

        val output = runProgram(input, "1.0")
        assertEquals("12", output)
    }

    @Test
    fun `test conditional execution if branch in version 1_1`() {
        val input =
            """
            if (true) {
                println("Executed True Branch");
            } else {
                println("Executed False Branch");
            }
            """.trimIndent()

        val output = runProgram(input, "1.1")
        assertEquals("Executed True Branch", output)
    }

    @Test
    fun `test conditional execution else branch in version 1_1`() {
        val input =
            """
            if (false) {
                println("Executed True Branch");
            } else {
                println("Executed Else Branch");
            }
            """.trimIndent()

        val output = runProgram(input, "1.1")
        assertEquals("Executed Else Branch", output)
    }

    @Test
    fun `the name of a data type is not a value`() {
        // Lo rechaza el parser, antes de ejecutar nada: `number` no puede empezar una expresión.
        val exception =
            assertThrows<ParserException> {
                runProgram("let x: string = number;\nprintln(x);", "1.0")
            }

        assertEquals("Expected an expression but found 'number'", exception.message)
    }

    @Test
    fun `test const reassignation throws exception in version 1_1`() {
        val input =
            """
            const pi : number = 3;
            pi = 4;
            """.trimIndent()

        assertThrows<RuntimeException> {
            runProgram(input, "1.1")
        }
    }

    // --- El tipo declarado se cumple también cuando el valor no es un literal ---

    @Test
    fun `a variable of another type cannot initialise a declaration`() {
        val error =
            assertThrows<InterpreterException> {
                runProgram("let s: string = \"a\";\nlet n: number = s;")
            }
        assertEquals("Invalid expression for type number", error.message)
    }

    @Test
    fun `a variable declared without a value only accepts its declared type`() {
        val error =
            assertThrows<InterpreterException> {
                runProgram("let x: number;\nx = \"hola\";")
            }
        assertEquals("Invalid expression for type number", error.message)
    }

    @Test
    fun `a declaration accepts variables and operations of its declared type`() {
        val output = runProgram("let a: number = 2;\nlet b: number = a * 3;\nlet s: string = \"b = \" + b;\nprintln(s);")
        assertEquals("b = 6", output)
    }

    @Test
    fun `a variable declared without a value accepts a value of its declared type`() {
        val output = runProgram("let x: number;\nlet y: number = 4;\nx = y + 1;\nprintln(x);")
        assertEquals("5", output)
    }
}
