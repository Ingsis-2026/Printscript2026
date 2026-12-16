package parser

import ast.ASTNode

/**
 * Sabe leer un tipo de sentencia: cómo empieza, qué tokens lleva y dónde termina.
 *
 * Agregar una sentencia al lenguaje es escribir una implementación y sumarla a la [Grammar] de
 * su versión. Ni el [Parser] ni las demás sentencias cambian, porque cada una consume
 * exactamente sus propios tokens, su `;` o su bloque incluidos.
 */
interface StatementParser {
    /**
     * Si la sentencia que sigue es de este tipo. Mira sólo el comienzo (el primer token, o los
     * dos primeros) y no consume nada.
     *
     * Dos sentencias de la misma [Grammar] no pueden empezar igual: si ambas responden `true`,
     * [Grammar.parseStatement] lo rechaza en vez de depender del orden en que se registraron.
     */
    fun startsAt(cursor: TokenCursor): Boolean

    /**
     * Consume la sentencia completa y devuelve su nodo. Recibe la [grammar] para lo que la
     * sentencia contiene: expresiones y, si tiene, bloques con otras sentencias adentro.
     */
    fun parse(
        cursor: TokenCursor,
        grammar: Grammar,
    ): ASTNode
}
