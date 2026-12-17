package interpreter.evaluators

import ast.LiteralKind
import ast.LiteralNode
import interpreter.Interpreter
import interpreter.InterpreterException

class LiteralEvaluator : NodeEvaluator<LiteralNode> {
    override val nodeType = LiteralNode::class

    override fun evaluate(
        node: LiteralNode,
        interpreter: Interpreter,
    ): Any? =
        when (node.kind) {
            LiteralKind.NUMBER -> {
                node.value.toIntOrNull() ?: node.value.toDoubleOrNull()
                    ?: throw InterpreterException("Invalid number literal: ${node.value}")
            }
            LiteralKind.STRING -> node.value
            LiteralKind.BOOLEAN ->
                when (node.value) {
                    "true" -> true
                    "false" -> false
                    else -> throw InterpreterException("Invalid boolean value: ${node.value}")
                }
            LiteralKind.IDENTIFIER ->
                interpreter.variables.valueOf(node.value)
                    ?: throw InterpreterException("Undefined variable: ${node.value}")
        }
}
