package ast

import token.TokenPosition

sealed class ASTNode {
    abstract val position: TokenPosition
}

/** Qué clase de valor escrito es un [LiteralNode]. Lo decide el parser; quien recorre el árbol no ve tokens. */
enum class LiteralKind { NUMBER, STRING, BOOLEAN }

/** Las operaciones que puede tener un [BinaryNode]. [symbol] es cómo se escribe en el fuente. */
enum class Operator(
    val symbol: String,
) {
    PLUS("+"),
    MINUS("-"),
    TIMES("*"),
    DIVIDE("/"),
    GREATER(">"),
    LESS("<"),
}

/** Un valor suelto, sin operaciones: algo escrito ([LiteralNode]) o el nombre de una variable ([IdentifierNode]). */
sealed class ValueNode : ASTNode()

data class LiteralNode(
    val value: String,
    val kind: LiteralKind,
    override val position: TokenPosition,
) : ValueNode()

/**
 * El uso de una variable por su nombre, como la `x` de `x + 1`. No es un literal: su valor no
 * está escrito en el fuente sino que se busca al ejecutar.
 */
data class IdentifierNode(
    val name: String,
    override val position: TokenPosition,
) : ValueNode()

data class BinaryNode(
    val left: ASTNode,
    val right: ASTNode,
    val operator: Operator,
    override val position: TokenPosition,
) : ASTNode()

data class PrintNode(
    val expression: ASTNode,
    override val position: TokenPosition,
) : ASTNode()

data class DeclarationNode(
    val keyword: String,
    val id: String,
    val dataType: DataType,
    val expression: ASTNode,
    override val position: TokenPosition,
) : ASTNode()

data class AssignationNode(
    val id: String,
    val expression: ASTNode,
    override val position: TokenPosition,
) : ASTNode()

data class BlockNode(
    val nodes: List<ASTNode>,
    override val position: TokenPosition,
) : ASTNode()

data class ConditionalNode(
    /** Un valor suelto, no una operación: una variable o `true`/`false`, como define 1.1. */
    val condition: ValueNode,
    val thenBlock: ASTNode,
    /** Un `if` sin `else` lo lleva en [NilNode]: "sin else" se escribe de una sola forma. */
    val elseBlock: ASTNode = NilNode,
    override val position: TokenPosition,
) : ASTNode()

data class FunctionNode(
    val functionName: String,
    val expression: ASTNode,
    override val position: TokenPosition,
) : ASTNode()

data object NilNode : ASTNode() {
    override val position: TokenPosition
        get() = TokenPosition(0, 0)
}
