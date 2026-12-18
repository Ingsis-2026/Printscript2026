package interpreter.evaluators

import ast.AssignationNode
import interpreter.ExternalInput
import interpreter.Interpreter
import interpreter.InterpreterException

class AssignmentEvaluator : NodeEvaluator<AssignationNode> {
    override val nodeType = AssignationNode::class

    override fun evaluate(
        node: AssignationNode,
        interpreter: Interpreter,
    ): Any? {
        val value =
            interpreter.execute(node.expression)
                ?: throw InterpreterException("Invalid assignment in Assignment")

        val resolved = resolveExternalInput(value, node.id, interpreter)

        rejectInvalidReassignment(node.id, resolved, interpreter)

        interpreter.variables.assign(node.id, resolved)
        return resolved
    }

    /** El tipo de un valor leído de afuera lo fija el tipo declarado de la variable destino. */
    private fun resolveExternalInput(
        value: Any,
        id: String,
        interpreter: Interpreter,
    ): Any {
        if (value !is ExternalInput) return value
        val declaredType =
            interpreter.variables.declarationOf(id)?.declaredType
                ?: throw InterpreterException("No se puede asignar ${value.origin} a '$id': la variable no fue declarada")
        return value.asType(declaredType)
    }

    /**
     * El tipo que manda es el declarado, aunque la variable todavía no tenga valor: así
     * `let x: number; x = "hola";` falla igual que `let x: number = 1; x = "hola";`.
     *
     * Una variable que nunca se declaró no tiene tipo declarado, y se compara con el de su valor
     * actual. Un Int y un Double son el mismo `number`: reasignar 5 con 2.5 es válido.
     */
    private fun rejectInvalidReassignment(
        id: String,
        value: Any,
        interpreter: Interpreter,
    ) {
        val declaration = interpreter.variables.declarationOf(id)
        if (declaration != null && declaration.isConstant) {
            throw InterpreterException("No es posible reasignar una variable de tipo ${declaration.keyword}")
        }

        val expected = declaration?.declaredType ?: interpreter.variables.valueOf(id)?.let { dataTypeOf(it) } ?: return
        requireDeclaredType(value, expected)
    }
}
