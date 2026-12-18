package interpreter.evaluators

import ast.IdentifierNode
import interpreter.Interpreter
import interpreter.InterpreterException

/** El valor actual de una variable. Que exista se sabe recién acá: el parser no lleva la tabla de variables. */
class IdentifierEvaluator : NodeEvaluator<IdentifierNode> {
    override val nodeType = IdentifierNode::class

    override fun evaluate(
        node: IdentifierNode,
        interpreter: Interpreter,
    ): Any? =
        interpreter.variables.valueOf(node.name)
            ?: throw InterpreterException("Undefined variable: ${node.name}")
}
