package com.er453r.codingpuzzles.utils

import io.ksmt.KContext
import io.ksmt.decl.KArithUnaryMinusDecl
import io.ksmt.expr.KExpr
import io.ksmt.expr.KInt32NumExpr
import io.ksmt.expr.KInt64NumExpr
import io.ksmt.expr.KIntBigNumExpr
import io.ksmt.expr.KIntNumExpr
import io.ksmt.expr.KRealNumExpr
import io.ksmt.solver.KSolverStatus
import io.ksmt.solver.z3.KZ3Solver
import io.ksmt.sort.KBoolSort
import io.ksmt.sort.KRealSort
import java.math.BigDecimal
import java.math.BigInteger
import java.math.MathContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class EquationSolver(
    initialEquations: Iterable<String> = emptyList(),
    private val timeout: Duration = 5.seconds,
    private val mathContext: MathContext = MathContext.DECIMAL64,
) {
    private val equations = mutableListOf<String>()

    init {
        addEquations(initialEquations)
    }

    data class Vec2(
        val x: BigDecimal?,
        val y: BigDecimal?,
    ) {
        override fun toString(): String = "($x, $y)"
    }

    sealed interface SolveResult<out T> {
        /** The system fixes the symbol to a single value. */
        data class Unique<T>(
            val value: T,
            val exact: String,
        ) : SolveResult<T>

        /** The system is satisfiable, but the symbol has more than one valid value. */
        data class Multiple<T>(
            val sampleValue: T,
            val exact: String,
        ) : SolveResult<T>

        /** No values satisfy all equations simultaneously. */
        data object Unsatisfiable : SolveResult<Nothing>

        /** Z3 timed out or could not decide the system. */
        data object Unknown : SolveResult<Nothing>

        /** The requested symbol does not appear in any added equation. */
        data class SymbolNotFound(val symbol: String) : SolveResult<Nothing>
    }

    fun addEquation(equation: String): EquationSolver = apply {
        require(equation.isNotBlank()) { "Equation must not be blank." }
        equations += equation.trim()
    }

    fun addEquations(equations: Iterable<String>): EquationSolver = apply {
        equations.forEach { addEquation(it) }
    }

    fun addEquations(vararg equations: String): EquationSolver = apply {
        equations.forEach { addEquation(it) }
    }

    fun clear(): EquationSolver = apply {
        equations.clear()
    }

    // -------------------------------------------------------------------------
    // 1D Scalar API
    // -------------------------------------------------------------------------

    /**
     * Solves a 1D scalar system for [symbol], returning its decimal value or `null`
     * if unsatisfiable, unknown, or not found.
     */
    fun solveFor(symbol: String): BigDecimal? = when (val result = solveDetailed(symbol)) {
        is SolveResult.Unique -> result.value
        is SolveResult.Multiple -> result.sampleValue
        else -> null
    }

    /**
     * Solves a 1D scalar system for [symbol] and verifies whether the solution is unique.
     */
    fun solveDetailed(symbol: String): SolveResult<BigDecimal?> {
        require(equations.isNotEmpty()) { "Add at least one equation before solving." }

        return KContext().use { ctx ->
            val vars = VariableStore()
            val assertions = buildAssertions(ctx, Mode.SCALAR, vars)
            val target = vars.scalars[symbol] ?: return SolveResult.SymbolNotFound(symbol)

            KZ3Solver(ctx).use { solver ->
                assertions.forEach { solver.assert(it) }

                when (solver.check(timeout)) {
                    KSolverStatus.UNSAT -> SolveResult.Unsatisfiable
                    KSolverStatus.UNKNOWN -> SolveResult.Unknown
                    KSolverStatus.SAT -> {
                        val evaluated = solver.model().eval(target, isComplete = true)
                        val (decimal, exactText) = formatRealExpr(evaluated)

                        solver.assert(ctx.mkNot(ctx.mkEq(target, evaluated)))
                        when (solver.check(timeout)) {
                            KSolverStatus.UNSAT -> SolveResult.Unique(decimal, exactText)
                            else -> SolveResult.Multiple(decimal, exactText)
                        }
                    }
                }
            }
        }
    }

    /**
     * Returns one satisfying assignment for every 1D scalar symbol, or `null` if UNSAT/UNKNOWN.
     */
    fun solveAll(): Map<String, BigDecimal?>? {
        require(equations.isNotEmpty()) { "Add at least one equation before solving." }

        return KContext().use { ctx ->
            val vars = VariableStore()
            val assertions = buildAssertions(ctx, Mode.SCALAR, vars)

            KZ3Solver(ctx).use { solver ->
                assertions.forEach { solver.assert(it) }
                if (solver.check(timeout) != KSolverStatus.SAT) return null

                val model = solver.model()
                vars.scalars.mapValues { (_, expr) ->
                    formatRealExpr(model.eval(expr, isComplete = true)).first
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // 2D Vector API
    // -------------------------------------------------------------------------

    /**
     * Solves a 2D vector system for [symbol], returning its `(x, y)` vector or `null`
     * if unsatisfiable, unknown, or not found.
     */
    fun solveForVector(symbol: String): Vec2? = when (val result = solveDetailedVector(symbol)) {
        is SolveResult.Unique -> result.value
        is SolveResult.Multiple -> result.sampleValue
        else -> null
    }

    /**
     * Solves a 2D vector system for [symbol] and verifies whether the vector solution is unique.
     */
    fun solveDetailedVector(symbol: String): SolveResult<Vec2> {
        require(equations.isNotEmpty()) { "Add at least one equation before solving." }

        return KContext().use { ctx ->
            val vars = VariableStore()
            val assertions = buildAssertions(ctx, Mode.VECTOR_2D, vars)
            val target = vars.vectors[symbol] ?: return SolveResult.SymbolNotFound(symbol)

            KZ3Solver(ctx).use { solver ->
                assertions.forEach { solver.assert(it) }

                when (solver.check(timeout)) {
                    KSolverStatus.UNSAT -> SolveResult.Unsatisfiable
                    KSolverStatus.UNKNOWN -> SolveResult.Unknown
                    KSolverStatus.SAT -> {
                        val model = solver.model()
                        val evalX = model.eval(target.x, isComplete = true)
                        val evalY = model.eval(target.y, isComplete = true)
                        val (decX, exactX) = formatRealExpr(evalX)
                        val (decY, exactY) = formatRealExpr(evalY)
                        val vec = Vec2(decX, decY)
                        val exactText = "($exactX, $exactY)"

                        // Check whether any other (x, y) pair also satisfies the system.
                        val sameVector = ctx.mkAnd(ctx.mkEq(target.x, evalX), ctx.mkEq(target.y, evalY))
                        solver.assert(ctx.mkNot(sameVector))
                        when (solver.check(timeout)) {
                            KSolverStatus.UNSAT -> SolveResult.Unique(vec, exactText)
                            else -> SolveResult.Multiple(vec, exactText)
                        }
                    }
                }
            }
        }
    }

    /**
     * Returns one satisfying `(x, y)` assignment for every 2D vector symbol,
     * or `null` if UNSAT/UNKNOWN.
     */
    fun solveAllVectors(): Map<String, Vec2>? {
        require(equations.isNotEmpty()) { "Add at least one equation before solving." }

        return KContext().use { ctx ->
            val vars = VariableStore()
            val assertions = buildAssertions(ctx, Mode.VECTOR_2D, vars)

            KZ3Solver(ctx).use { solver ->
                assertions.forEach { solver.assert(it) }
                if (solver.check(timeout) != KSolverStatus.SAT) return null

                val model = solver.model()
                vars.vectors.mapValues { (_, vecExpr) ->
                    val x = formatRealExpr(model.eval(vecExpr.x, isComplete = true)).first
                    val y = formatRealExpr(model.eval(vecExpr.y, isComplete = true)).first
                    Vec2(x, y)
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Internal Model & Formatting Helpers
    // -------------------------------------------------------------------------

    private enum class Mode { SCALAR, VECTOR_2D }

    private sealed interface Value {
        data class Scalar(val expr: KExpr<KRealSort>) : Value
        data class Vec2Expr(val x: KExpr<KRealSort>, val y: KExpr<KRealSort>) : Value
    }

    private class VariableStore {
        val scalars = linkedMapOf<String, KExpr<KRealSort>>()
        val vectors = linkedMapOf<String, Value.Vec2Expr>()
    }

    private fun buildAssertions(
        ctx: KContext,
        mode: Mode,
        vars: VariableStore,
    ): List<KExpr<KBoolSort>> {
        val assertions = mutableListOf<KExpr<KBoolSort>>()
        for (eq in equations) {
            val tokens = Tokenizer(eq).tokenize()
            val parser = Parser(ctx, mode, tokens, vars, assertions)
            assertions += parser.parseRelation()
        }
        return assertions
    }

    private fun formatRealExpr(expr: KExpr<KRealSort>): Pair<BigDecimal?, String> {
        val rational = extractRational(expr)
            ?: return null to expr.toString()

        var (num, den) = rational
        if (den < BigInteger.ZERO) {
            num = num.negate()
            den = den.negate()
        }
        val exactText = if (den == BigInteger.ONE) num.toString() else "$num/$den"
        val decimal = toBigDecimal(num, den)
        return decimal to exactText
    }

    private fun extractRational(expr: KExpr<KRealSort>): Pair<BigInteger, BigInteger>? = when (expr) {
        is KRealNumExpr -> expr.numerator.toBigInteger() to expr.denominator.toBigInteger()
//        is KArithUnaryMinusDecl<*> -> {
//            @Suppress("UNCHECKED_CAST")
//            extractRational(expr.arg as KExpr<KRealSort>)?.let { (n, d) -> n.negate() to d }
//        }
        else -> null
    }

    private fun KIntNumExpr.toBigInteger(): BigInteger = when (this) {
        is KInt32NumExpr -> BigInteger.valueOf(value.toLong())
        is KInt64NumExpr -> BigInteger.valueOf(value)
        is KIntBigNumExpr -> value
        else -> BigInteger(toString())
    }

    private fun toBigDecimal(numerator: BigInteger, denominator: BigInteger): BigDecimal {
        val raw = try {
            BigDecimal(numerator).divide(BigDecimal(denominator))
        } catch (_: ArithmeticException) {
            BigDecimal(numerator).divide(BigDecimal(denominator), mathContext)
        }
        val stripped = raw.stripTrailingZeros()
        return when {
            stripped.compareTo(BigDecimal.ZERO) == 0 -> BigDecimal.ZERO
            stripped.scale() < 0 -> stripped.setScale(0)
            else -> stripped
        }
    }

    // -------------------------------------------------------------------------
    // Tokenizer
    // -------------------------------------------------------------------------

    private enum class TokenType {
        NUMBER, IDENT,
        PLUS, MINUS, STAR, SLASH, CARET,
        LPAREN, RPAREN, COMMA, DOT,
        EQ, NEQ, LT, LTE, GT, GTE,
        EOF,
    }

    private data class Token(val type: TokenType, val text: String, val pos: Int)

    private class Tokenizer(private val input: String) {
        private var index = 0

        fun tokenize(): List<Token> {
            val tokens = mutableListOf<Token>()
            while (index < input.length) {
                val c = input[index]
                when {
                    c.isWhitespace() -> index++
                    c.isDigit() || (c == '.' && peek(1)?.isDigit() == true) -> tokens += readNumber()
                    c.isLetter() || c == '_' -> tokens += readIdent()
                    c == '=' && peek(1) == '=' -> { tokens += Token(TokenType.EQ, "==", index); index += 2 }
                    c == '!' && peek(1) == '=' -> { tokens += Token(TokenType.NEQ, "!=", index); index += 2 }
                    c == '<' && peek(1) == '=' -> { tokens += Token(TokenType.LTE, "<=", index); index += 2 }
                    c == '>' && peek(1) == '=' -> { tokens += Token(TokenType.GTE, ">=", index); index += 2 }
                    c == '=' -> { tokens += Token(TokenType.EQ, "=", index); index++ }
                    c == '<' -> { tokens += Token(TokenType.LT, "<", index); index++ }
                    c == '>' -> { tokens += Token(TokenType.GT, ">", index); index++ }
                    c == '+' -> { tokens += Token(TokenType.PLUS, "+", index); index++ }
                    c == '-' -> { tokens += Token(TokenType.MINUS, "-", index); index++ }
                    c == '*' -> { tokens += Token(TokenType.STAR, "*", index); index++ }
                    c == '/' -> { tokens += Token(TokenType.SLASH, "/", index); index++ }
                    c == '^' -> { tokens += Token(TokenType.CARET, "^", index); index++ }
                    c == '(' -> { tokens += Token(TokenType.LPAREN, "(", index); index++ }
                    c == ')' -> { tokens += Token(TokenType.RPAREN, ")", index); index++ }
                    c == ',' -> { tokens += Token(TokenType.COMMA, ",", index); index++ }
                    c == '.' -> { tokens += Token(TokenType.DOT, ".", index); index++ }
                    else -> throw IllegalArgumentException("Unexpected character '$c' at position $index in \"$input\"")
                }
            }
            tokens += Token(TokenType.EOF, "", index)
            return tokens
        }

        private fun peek(offset: Int): Char? = input.getOrNull(index + offset)

        private fun readNumber(): Token {
            val start = index
            var hasDot = false
            while (index < input.length) {
                val c = input[index]
                when {
                    c.isDigit() -> index++
                    c == '.' && !hasDot -> { hasDot = true; index++ }
                    else -> break
                }
            }
            if (index < input.length && (input[index] == 'e' || input[index] == 'E')) {
                val expStart = index++
                if (index < input.length && (input[index] == '+' || input[index] == '-')) index++
                val digitsStart = index
                while (index < input.length && input[index].isDigit()) index++
                if (index == digitsStart) {
                    throw IllegalArgumentException("Invalid scientific notation at position $expStart in \"$input\"")
                }
            }
            return Token(TokenType.NUMBER, input.substring(start, index), start)
        }

        private fun readIdent(): Token {
            val start = index
            while (index < input.length && (input[index].isLetterOrDigit() || input[index] == '_')) {
                index++
            }
            return Token(TokenType.IDENT, input.substring(start, index), start)
        }
    }

    // -------------------------------------------------------------------------
    // Recursive-Descent Parser -> Typed KSMT AST (Scalar or Vec2Expr)
    // -------------------------------------------------------------------------

    private class Parser(
        private val ctx: KContext,
        private val mode: Mode,
        private val tokens: List<Token>,
        private val vars: VariableStore,
        private val sideConstraints: MutableList<KExpr<KBoolSort>>,
    ) {
        private var pos = 0

        private fun current(): Token = tokens[pos]
        private fun peek(offset: Int): Token? = tokens.getOrNull(pos + offset)
        private fun advance(): Token = tokens[pos++]

        fun parseRelation(): KExpr<KBoolSort> {
            val left = parseAdditive()
            val op = advance()
            val right = parseAdditive()

            if (current().type != TokenType.EOF) {
                throw IllegalArgumentException("Unexpected token '${current().text}' at position ${current().pos}")
            }

            return when {
                left is Value.Scalar && right is Value.Scalar -> compareScalars(left.expr, op, right.expr)
                left is Value.Vec2Expr && right is Value.Vec2Expr -> compareVectors(left, op, right)
                else -> throw IllegalArgumentException(
                    "Cannot compare a 2D vector with a scalar at position ${op.pos}."
                )
            }
        }

        private fun compareScalars(
            left: KExpr<KRealSort>,
            op: Token,
            right: KExpr<KRealSort>,
        ): KExpr<KBoolSort> = with(ctx) {
            when (op.type) {
                TokenType.EQ -> mkEq(left, right)
                TokenType.NEQ -> mkNot(mkEq(left, right))
                TokenType.LT -> mkArithLt(left, right)
                TokenType.LTE -> mkArithLe(left, right)
                TokenType.GT -> mkArithGt(left, right)
                TokenType.GTE -> mkArithGe(left, right)
                else -> throw IllegalArgumentException(
                    "Expected a comparison operator (=, !=, <, <=, >, >=) at position ${op.pos}, found '${op.text}'"
                )
            }
        }

        private fun compareVectors(
            left: Value.Vec2Expr,
            op: Token,
            right: Value.Vec2Expr,
        ): KExpr<KBoolSort> = with(ctx) {
            val eqBoth = mkAnd(mkEq(left.x, right.x), mkEq(left.y, right.y))
            when (op.type) {
                TokenType.EQ -> eqBoth
                TokenType.NEQ -> mkNot(eqBoth)
                TokenType.LT, TokenType.LTE, TokenType.GT, TokenType.GTE -> throw IllegalArgumentException(
                    "Ordering operator '${op.text}' at position ${op.pos} is only supported on scalars. " +
                            "Compare vector components (e.g., a.x > 0) or lengths (e.g., len(a) > 5) instead."
                )
                else -> throw IllegalArgumentException(
                    "Expected '=' or '!=' between 2D vectors at position ${op.pos}, found '${op.text}'"
                )
            }
        }

        private fun parseAdditive(): Value {
            var left = parseMultiplicative()
            while (current().type == TokenType.PLUS || current().type == TokenType.MINUS) {
                val op = advance()
                val right = parseMultiplicative()
                left = combineAdditive(left, op, right)
            }
            return left
        }

        private fun combineAdditive(left: Value, op: Token, right: Value): Value {
            val isAdd = op.type == TokenType.PLUS
            return when {
                left is Value.Scalar && right is Value.Scalar -> Value.Scalar(
                    if (isAdd) ctx.mkArithAdd(left.expr, right.expr) else ctx.mkArithSub(left.expr, right.expr)
                )
                left is Value.Vec2Expr && right is Value.Vec2Expr -> Value.Vec2Expr(
                    x = if (isAdd) ctx.mkArithAdd(left.x, right.x) else ctx.mkArithSub(left.x, right.x),
                    y = if (isAdd) ctx.mkArithAdd(left.y, right.y) else ctx.mkArithSub(left.y, right.y),
                )
                else -> throw IllegalArgumentException(
                    "Cannot apply '${op.text}' to a scalar and a 2D vector at position ${op.pos}."
                )
            }
        }

        private fun parseMultiplicative(): Value {
            var left = parseUnary()
            while (true) {
                when (current().type) {
                    TokenType.STAR -> {
                        val op = advance()
                        left = multiply(left, parseUnary(), op.pos)
                    }
                    TokenType.SLASH -> {
                        val op = advance()
                        left = divide(left, parseUnary(), op.pos)
                    }
                    // Implicit multiplication: "2a", "2(4, 5)", "3(a + b)"
                    TokenType.IDENT, TokenType.LPAREN -> {
                        val posBefore = current().pos
                        left = multiply(left, parsePower(), posBefore)
                    }
                    else -> return left
                }
            }
        }

        private fun multiply(left: Value, right: Value, pos: Int): Value = when {
            left is Value.Scalar && right is Value.Scalar ->
                Value.Scalar(ctx.mkArithMul(left.expr, right.expr))
            left is Value.Scalar && right is Value.Vec2Expr ->
                Value.Vec2Expr(ctx.mkArithMul(left.expr, right.x), ctx.mkArithMul(left.expr, right.y))
            left is Value.Vec2Expr && right is Value.Scalar ->
                Value.Vec2Expr(ctx.mkArithMul(left.x, right.expr), ctx.mkArithMul(left.y, right.expr))
            else -> throw IllegalArgumentException(
                "Cannot multiply two 2D vectors directly at position $pos. Use dot(a, b) or cross(a, b) instead."
            )
        }

        private fun divide(left: Value, right: Value, pos: Int): Value {
            val divisor = right as? Value.Scalar
                ?: throw IllegalArgumentException("Cannot divide by a 2D vector at position $pos.")
            sideConstraints += ctx.mkNot(ctx.mkEq(divisor.expr, ctx.mkRealNum(0)))

            return when (left) {
                is Value.Scalar -> Value.Scalar(ctx.mkArithDiv(left.expr, divisor.expr))
                is Value.Vec2Expr -> Value.Vec2Expr(
                    ctx.mkArithDiv(left.x, divisor.expr),
                    ctx.mkArithDiv(left.y, divisor.expr),
                )
            }
        }

        private fun parseUnary(): Value = when (current().type) {
            TokenType.PLUS -> {
                advance()
                parseUnary()
            }
            TokenType.MINUS -> {
                advance()
                when (val inner = parseUnary()) {
                    is Value.Scalar -> Value.Scalar(ctx.mkArithUnaryMinus(inner.expr))
                    is Value.Vec2Expr -> Value.Vec2Expr(
                        ctx.mkArithUnaryMinus(inner.x),
                        ctx.mkArithUnaryMinus(inner.y),
                    )
                }
            }
            else -> parsePower()
        }

        private fun parsePower(): Value {
            val base = parsePostfix()
            if (current().type != TokenType.CARET) return base

            val op = advance()
            val exponent = parseUnary()
            if (base !is Value.Scalar || exponent !is Value.Scalar) {
                throw IllegalArgumentException("Exponentiation '^' at position ${op.pos} is only supported on scalars.")
            }
            return Value.Scalar(ctx.mkArithPower(base.expr, exponent.expr))
        }

        private fun parsePostfix(): Value {
            var value = parsePrimary()
            while (current().type == TokenType.DOT) {
                val dot = advance()
                if (mode != Mode.VECTOR_2D) {
                    throw IllegalArgumentException(
                        "Component access ('.x' / '.y') at position ${dot.pos} is only supported in 2D vector mode."
                    )
                }
                val prop = current()
                if (prop.type != TokenType.IDENT) {
                    throw IllegalArgumentException("Expected 'x' or 'y' after '.' at position ${prop.pos}.")
                }
                advance()
                val vec = value as? Value.Vec2Expr
                    ?: throw IllegalArgumentException("Cannot access '.${prop.text}' on a scalar at position ${dot.pos}.")
                value = when (prop.text) {
                    "x" -> Value.Scalar(vec.x)
                    "y" -> Value.Scalar(vec.y)
                    else -> throw IllegalArgumentException(
                        "Unknown 2D vector component '.${prop.text}' at position ${prop.pos}; expected '.x' or '.y'."
                    )
                }
            }
            return value
        }

        private fun parsePrimary(): Value {
            val token = current()
            return when (token.type) {
                TokenType.NUMBER -> {
                    advance()
                    Value.Scalar(decimalToRealExpr(token.text))
                }
                TokenType.IDENT -> {
                    if (mode == Mode.VECTOR_2D &&
                        peek(1)?.type == TokenType.LPAREN &&
                        token.text in VECTOR_FUNCTIONS
                    ) {
                        parseVectorFunctionCall()
                    } else {
                        advance()
                        resolveSymbol(token.text)
                    }
                }
                TokenType.LPAREN -> parseParenthesizedOrTuple()
                else -> throw IllegalArgumentException(
                    "Expected number, symbol, or '(' at position ${token.pos}, found '${token.text}'"
                )
            }
        }

        private fun resolveSymbol(name: String): Value = when (mode) {
            Mode.SCALAR -> Value.Scalar(
                vars.scalars.getOrPut(name) { ctx.mkConst(name, ctx.realSort) }
            )
            Mode.VECTOR_2D -> vars.vectors.getOrPut(name) {
                Value.Vec2Expr(
                    x = ctx.mkConst("${name}__x", ctx.realSort),
                    y = ctx.mkConst("${name}__y", ctx.realSort),
                )
            }
        }

        private fun parseParenthesizedOrTuple(): Value {
            val openPos = advance().pos // consume '('
            val first = parseAdditive()

            if (current().type == TokenType.COMMA) {
                val commaPos = advance().pos
                if (mode != Mode.VECTOR_2D) {
                    throw IllegalArgumentException(
                        "2D vector tuple '(x, y)' at position $openPos is not valid in 1D mode. " +
                                "Use solveForVector(), solveDetailedVector(), or solveAllVectors() instead."
                    )
                }
                val second = parseAdditive()
                if (current().type == TokenType.COMMA) {
                    throw IllegalArgumentException(
                        "Only 2D vectors '(x, y)' are supported; unexpected ',' at position ${current().pos}."
                    )
                }
                if (current().type != TokenType.RPAREN) {
                    throw IllegalArgumentException("Missing closing ')' for 2D vector at position ${current().pos}.")
                }
                advance()

                if (first !is Value.Scalar || second !is Value.Scalar) {
                    throw IllegalArgumentException(
                        "Both components of a 2D vector tuple at position $commaPos must be scalars."
                    )
                }
                return Value.Vec2Expr(first.expr, second.expr)
            }

            if (current().type != TokenType.RPAREN) {
                throw IllegalArgumentException("Missing closing ')' at position ${current().pos}.")
            }
            advance()
            return first
        }

        private fun parseVectorFunctionCall(): Value {
            val fn = advance() // function name
            advance()          // consume '('
            val args = mutableListOf<Value>()
            if (current().type != TokenType.RPAREN) {
                args += parseAdditive()
                while (current().type == TokenType.COMMA) {
                    advance()
                    args += parseAdditive()
                }
            }
            if (current().type != TokenType.RPAREN) {
                throw IllegalArgumentException("Missing closing ')' for ${fn.text}(...) at position ${current().pos}.")
            }
            advance()

            return when (fn.text) {
                "dot" -> {
                    val (u, v) = expectTwoVectors(fn, args)
                    Value.Scalar(
                        ctx.mkArithAdd(ctx.mkArithMul(u.x, v.x), ctx.mkArithMul(u.y, v.y))
                    )
                }
                "cross" -> {
                    val (u, v) = expectTwoVectors(fn, args)
                    Value.Scalar(
                        ctx.mkArithSub(ctx.mkArithMul(u.x, v.y), ctx.mkArithMul(u.y, v.x))
                    )
                }
                "len2" -> {
                    val u = expectOneVector(fn, args)
                    Value.Scalar(
                        ctx.mkArithAdd(ctx.mkArithMul(u.x, u.x), ctx.mkArithMul(u.y, u.y))
                    )
                }
                "len" -> {
                    val u = expectOneVector(fn, args)
                    val s = ctx.mkFreshConst("len", ctx.realSort)
                    sideConstraints += ctx.mkArithGe(s, ctx.mkRealNum(0))
                    sideConstraints += ctx.mkEq(
                        ctx.mkArithMul(s, s),
                        ctx.mkArithAdd(ctx.mkArithMul(u.x, u.x), ctx.mkArithMul(u.y, u.y)),
                    )
                    Value.Scalar(s)
                }
                else -> throw IllegalArgumentException("Unknown function '${fn.text}' at position ${fn.pos}.")
            }
        }

        private fun expectOneVector(fn: Token, args: List<Value>): Value.Vec2Expr {
            if (args.size != 1 || args[0] !is Value.Vec2Expr) {
                throw IllegalArgumentException("${fn.text}(v) requires 1 2D vector argument at position ${fn.pos}.")
            }
            return args[0] as Value.Vec2Expr
        }

        private fun expectTwoVectors(fn: Token, args: List<Value>): Pair<Value.Vec2Expr, Value.Vec2Expr> {
            if (args.size != 2 || args[0] !is Value.Vec2Expr || args[1] !is Value.Vec2Expr) {
                throw IllegalArgumentException("${fn.text}(u, v) requires 2 2D vector arguments at position ${fn.pos}.")
            }
            return (args[0] as Value.Vec2Expr) to (args[1] as Value.Vec2Expr)
        }

        private fun decimalToRealExpr(raw: String): KRealNumExpr {
            val bd = BigDecimal(raw)
            return if (bd.scale() <= 0) {
                ctx.mkRealNum(ctx.mkIntNum(bd.toBigIntegerExact().toString()), ctx.mkIntNum(1))
            } else {
                val numerator = bd.unscaledValue()
                val denominator = BigInteger.TEN.pow(bd.scale())
                val gcd = numerator.gcd(denominator)
                ctx.mkRealNum(
                    ctx.mkIntNum((numerator / gcd).toString()),
                    ctx.mkIntNum((denominator / gcd).toString()),
                )
            }
        }

        companion object {
            private val VECTOR_FUNCTIONS = setOf("dot", "cross", "len", "len2")
        }
    }
}
