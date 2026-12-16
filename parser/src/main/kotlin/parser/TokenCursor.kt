package parser

import token.Token

/**
 * Recorre los tokens de a uno, en orden, y es lo único que comparten todas las sentencias.
 *
 * Cada sentencia consume sus tokens con [next] y [expect], así que el orden en que están escritos
 * se verifica al leerlos: si falta una pieza, el error apunta al primer token que no encaja.
 *
 * Es perezoso: sólo pide al flujo de entrada los tokens que se miran, de a uno por delante.
 */
class TokenCursor(
    tokens: Iterator<Token>,
) {
    constructor(tokens: List<Token>) : this(tokens.iterator())

    private val source = tokens
    private val lookahead = ArrayDeque<Token>()
    private var lastRead: Token? = null

    /** Cuántos bloques `{ … }` están abiertos donde está el cursor. */
    var blockDepth: Int = 0
        private set

    /** El token [offset] posiciones más adelante, sin consumirlo, o `null` si el fuente terminó antes. */
    fun peek(offset: Int = 0): Token? {
        while (lookahead.size <= offset && source.hasNext()) lookahead.addLast(source.next())
        return lookahead.getOrNull(offset)
    }

    fun isAtEnd(): Boolean = peek() == null

    /** Consume el token siguiente. */
    fun next(): Token {
        val token = peek() ?: throw endOfInput("more code")
        lookahead.removeFirst()
        lastRead = token
        return token
    }

    /** Consume el token siguiente sólo si cumple [matches]. */
    fun nextIf(matches: (Token) -> Boolean): Token? = peek()?.takeIf(matches)?.let { next() }

    /**
     * Consume el token siguiente, que tiene que cumplir [matches]. Si no, el error dice qué se
     * esperaba ([what]) y apunta al token que se encontró en su lugar.
     */
    fun expect(
        what: String,
        matches: (Token) -> Boolean,
    ): Token {
        val token = peek() ?: throw endOfInput(what)
        if (!matches(token)) throw ParserException("Expected $what but found '${token.value}'", listOf(token))
        return next()
    }

    /**
     * Consume el `;` que termina una sentencia.
     *
     * Dentro de un bloque, la última sentencia puede omitirlo: el `}` que cierra el bloque la
     * termina igual, y no se consume porque es del bloque.
     */
    fun endStatement() {
        if (nextIf { it.endsStatement } != null) return
        if (blockDepth > 0 && peek()?.closesBlock == true) return
        val found = peek() ?: throw endOfInput("';' at the end of the statement")
        throw ParserException("Expected ';' at the end of the statement but found '${found.value}'", listOf(found))
    }

    /** Lo que se lea entre [enterBlock] y [exitBlock] está dentro de un bloque. */
    fun enterBlock() {
        blockDepth++
    }

    fun exitBlock() {
        blockDepth--
    }

    /** El fuente terminó cuando se esperaba algo más: el error se ubica al final del último token leído. */
    private fun endOfInput(what: String): ParserException {
        val end = lastRead?.getFinalPosition()
        return ParserException("Expected $what but the code ended", end, end)
    }
}
