package interpreter.evaluators

import ast.DataType
import interpreter.InterpreterException

/** El tipo de PrintScript de un valor en ejecución. Un Int y un Double son el mismo `number`. */
internal fun dataTypeOf(value: Any): DataType =
    when (value) {
        is Number -> DataType.NUMBER
        is String -> DataType.STRING
        is Boolean -> DataType.BOOLEAN
        else -> throw InterpreterException("El valor $value no tiene un tipo de PrintScript")
    }

/**
 * Rechaza [value] si no es del tipo [declared].
 *
 * El parser sólo puede revisar los literales, porque es lo único cuyo tipo se ve en el fuente. El
 * valor de una variable o de una operación con variables se conoce recién acá, así que el tipo
 * declarado se hace cumplir en ejecución.
 */
internal fun requireDeclaredType(
    value: Any,
    declared: DataType,
) {
    if (dataTypeOf(value) != declared) throw InterpreterException("Invalid expression for type ${declared.keyword}")
}
