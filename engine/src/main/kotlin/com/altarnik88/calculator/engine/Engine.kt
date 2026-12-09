package com.altarnik88.calculator.engine

import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

enum class AngleUnit { RAD, DEG, GRAD }

data class EvalConfig(
    val angle: AngleUnit = AngleUnit.RAD,
    val maxFractionDigits: Int = 6,
)

sealed class EvalResult {
    data class Ok(val value: Double, val formatted: String) : EvalResult()
    data class Err(val code: String, val message: String) : EvalResult()
}

fun evaluate(expr: String, config: EvalConfig): EvalResult = Engine(config).evaluate(expr)

fun preview(expr: String, config: EvalConfig): EvalResult =
    try {
        evaluate(expr, config)
    } catch (_: Throwable) {
        EvalResult.Err(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
    }

fun formatNumber(value: Double, maxFractionDigits: Int): String {
    if (!value.isFinite()) return value.toString()
    if (value == 0.0 || value == -0.0) return "0"
    val sign = if (value < 0.0) "-" else ""
    val absVal = abs(value)
    val scale = maxFractionDigits.coerceAtLeast(0)
    val plain = BigDecimal.valueOf(absVal)
        .setScale(scale, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
    val dot = plain.indexOf('.')
    val intPart = if (dot < 0) plain else plain.substring(0, dot)
    val frac = if (dot < 0) "" else plain.substring(dot + 1)
    val grouped = groupThousands(intPart)
    return if (frac.isEmpty()) "$sign$grouped" else "$sign$grouped.$frac"
}

private fun groupThousands(intPart: String): String {
    val sb = StringBuilder()
    val n = intPart.length
    for (i in intPart.indices) {
        if (i > 0 && (n - i) % 3 == 0) sb.append(' ')
        sb.append(intPart[i])
    }
    return sb.toString()
}

internal object ErrorCode {
    const val SYNTAX = "SYNTAX"
    const val DIVISION_BY_ZERO = "DIVISION_BY_ZERO"
    const val DOMAIN = "DOMAIN"
    const val OVERFLOW = "OVERFLOW"
    const val TAN_UNDEFINED = "TAN_UNDEFINED"
    const val FACTORIAL_NEGATIVE = "FACTORIAL_NEGATIVE"
    const val ZERO_TO_NEGATIVE = "ZERO_TO_NEGATIVE"
}

internal object ErrorMessage {
    const val SYNTAX = "Неполное или неверное выражение"
    const val DIV_ZERO = "Деление на ноль"
    const val SQRT_NEG = "Корень из отрицательного числа"
    const val LOG = "Логарифм определён только для положительных чисел"
    const val ASIN = "Арксинус определён на отрезке от -1 до 1"
    const val ACOS = "Арккосинус определён на отрезке от -1 до 1"
    const val TAN = "Тангенс не определён для этого угла"
    const val FACT = "Факториал определён для целых неотрицательных чисел"
    const val FACT_NEG = "Факториал не определён для отрицательных чисел"
    const val POWER = "Степень не определена"
    const val ZERO_TO_NEGATIVE = "Ноль в отрицательной степени не определён"
    const val OVERFLOW = "Переполнение"
}

/** Max recursive parens / prefix / ^ depth. Deeper input is OVERFLOW, not a JVM stack crash. */
internal const val MAX_PARSE_DEPTH = 64

private const val MAX_EXPRESSION_LENGTH = 4096
private const val TWO_POW_53 = 9007199254740992.0

private val KNOWN_IDENTS = arrayOf(
    "arcsin", "arccos", "arctan",
    "asin", "acos", "atan", "sqrt",
    "sin", "cos", "tan", "asn", "acs", "atn", "log",
    "ln", "lg", "pi", "e",
)

private fun isAsciiLetter(c: Char): Boolean = c in 'a'..'z' || c in 'A'..'Z'

private fun sourceParenNestingTooDeep(src: String): Boolean {
    var depth = 0
    for (c in src) {
        if (c == '(') {
            depth++
            if (depth > MAX_PARSE_DEPTH) return true
        } else if (c == ')' && depth > 0) {
            depth--
        }
    }
    return false
}

private fun parenNestingTooDeep(tokens: List<Token>): Boolean {
    var depth = 0
    for (t in tokens) {
        if (t.kind == TokenKind.LPAREN) {
            depth++
            if (depth > MAX_PARSE_DEPTH) return true
        } else if (t.kind == TokenKind.RPAREN && depth > 0) {
            depth--
        }
    }
    return false
}

private class EngineError(val code: String, override val message: String) : RuntimeException(message)

private sealed class Expr {
    data class Num(val value: Double) : Expr()
    data class Neg(val inner: Expr) : Expr()
    data class Binary(val op: Char, val left: Expr, val right: Expr) : Expr()
    data class Percent(val inner: Expr) : Expr()
    data class Fact(val inner: Expr) : Expr()
    data class Call(val name: String, val arg: Expr) : Expr()
    data class Sqrt(val inner: Expr) : Expr()
}

private enum class TokenKind {
    NUMBER, IDENT, PLUS, MINUS, MUL, DIV, POW, PERCENT, FACT, LPAREN, RPAREN, PI, E, SQRT, EOF
}

private data class Token(val kind: TokenKind, val text: String, val number: Double = 0.0)

private class Engine(private val config: EvalConfig) {
    fun evaluate(expr: String): EvalResult {
        return try {
            if (expr.length > MAX_EXPRESSION_LENGTH || expr.isBlank()) {
                return EvalResult.Err(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
            }
            if (sourceParenNestingTooDeep(expr)) {
                return EvalResult.Err(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
            }
            val tokens = Lexer(expr).tokenize()
            if (parenNestingTooDeep(tokens)) {
                return EvalResult.Err(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
            }
            val ast = Parser(tokens).parse()
            val value = eval(ast)
            if (!value.isFinite()) {
                return EvalResult.Err(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
            }
            EvalResult.Ok(value, formatNumber(value, config.maxFractionDigits))
        } catch (e: EngineError) {
            EvalResult.Err(e.code, e.message)
        } catch (_: StackOverflowError) {
            EvalResult.Err(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        } catch (_: Throwable) {
            EvalResult.Err(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
    }

    private fun eval(expr: Expr): Double {
        val value = when (expr) {
            is Expr.Num -> expr.value
            is Expr.Neg -> -eval(expr.inner)
            is Expr.Percent -> eval(expr.inner) / 100.0
            is Expr.Fact -> factorial(eval(expr.inner))
            is Expr.Sqrt -> {
                val x = eval(expr.inner)
                if (x < 0.0) fail(ErrorCode.DOMAIN, ErrorMessage.SQRT_NEG)
                sqrt(x)
            }
            is Expr.Call -> evalCall(expr.name, eval(expr.arg))
            is Expr.Binary -> when (expr.op) {
                '+', '-' -> evalAddChain(expr)
                '^' -> evalPowChain(expr)
                else -> evalBinary(expr)
            }
        }
        if (!value.isFinite()) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        return value
    }

    private fun evalAddChain(start: Expr.Binary): Double {
        val ops = ArrayList<Char>()
        val rights = ArrayList<Expr>()
        var cur: Expr = start
        while (cur is Expr.Binary && (cur.op == '+' || cur.op == '-')) {
            ops += cur.op
            rights += cur.right
            cur = cur.left
        }
        var acc = eval(cur)
        var accBarePercent = unwrapPercent(cur) != null
        for (idx in ops.lastIndex downTo 0) {
            val op = ops[idx]
            val right = rights[idx]
            val pct = unwrapPercent(right)
            acc = if (pct != null && !accBarePercent) {
                val p = eval(pct.first) * pct.second
                if (op == '+') acc + acc * p / 100.0 else acc - acc * p / 100.0
            } else {
                val rightVal = eval(right)
                if (op == '+') acc + rightVal else acc - rightVal
            }
            accBarePercent = accBarePercent && pct != null
            if (!acc.isFinite()) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        }
        return acc
    }

    private fun evalPowChain(start: Expr.Binary): Double {
        val nodes = ArrayList<Expr>()
        var cur: Expr = start
        while (cur is Expr.Binary && cur.op == '^') {
            nodes += cur.left
            cur = cur.right
        }
        nodes += cur
        var acc = eval(nodes.last())
        for (i in nodes.size - 2 downTo 0) {
            acc = powChecked(eval(nodes[i]), acc)
        }
        return acc
    }

    private fun unwrapPercent(expr: Expr): Pair<Expr, Double>? {
        var sign = 1.0
        var e = expr
        while (e is Expr.Neg) {
            sign = -sign
            e = e.inner
        }
        return if (e is Expr.Percent) e.inner to sign else null
    }

    private fun evalBinary(expr: Expr.Binary): Double {
        val left = eval(expr.left)
        val right = eval(expr.right)
        return when (expr.op) {
            '*' -> left * right
            '/' -> {
                if (right == 0.0) fail(ErrorCode.DIVISION_BY_ZERO, ErrorMessage.DIV_ZERO)
                left / right
            }
            else -> fail(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
    }

    private fun powChecked(base: Double, exp: Double): Double {
        if (base == 0.0 && exp < 0.0) {
            fail(ErrorCode.ZERO_TO_NEGATIVE, ErrorMessage.ZERO_TO_NEGATIVE)
        }
        if (base < 0.0 && !isIntegerValue(exp)) {
            fail(ErrorCode.DOMAIN, ErrorMessage.POWER)
        }
        val value = base.pow(exp)
        if (value.isNaN()) fail(ErrorCode.DOMAIN, ErrorMessage.POWER)
        if (!value.isFinite()) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        return value
    }

    private fun evalCall(name: String, x: Double): Double {
        return when (name) {
            "sin" -> sinAngle(x)
            "cos" -> cosAngle(x)
            "tan" -> tanAngle(x)
            "asn", "asin", "arcsin" -> {
                if (x < -1.0 || x > 1.0) fail(ErrorCode.DOMAIN, ErrorMessage.ASIN)
                fromRadExactAsin(x)
            }
            "acs", "acos", "arccos" -> {
                if (x < -1.0 || x > 1.0) fail(ErrorCode.DOMAIN, ErrorMessage.ACOS)
                fromRadExactAcos(x)
            }
            "atn", "atan", "arctan" -> fromRadExactAtan(x)
            "ln" -> {
                if (x <= 0.0) fail(ErrorCode.DOMAIN, ErrorMessage.LOG)
                ln(x)
            }
            "lg", "log" -> {
                if (x <= 0.0) fail(ErrorCode.DOMAIN, ErrorMessage.LOG)
                log10(x)
            }
            "sqrt" -> {
                if (x < 0.0) fail(ErrorCode.DOMAIN, ErrorMessage.SQRT_NEG)
                sqrt(x)
            }
            else -> fail(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
    }

    private fun sinAngle(x: Double): Double {
        return when (quadrant(x)) {
            0 -> 0.0
            1 -> 1.0
            2 -> 0.0
            3 -> -1.0
            else -> sin(toRad(x))
        }
    }

    private fun cosAngle(x: Double): Double {
        return when (quadrant(x)) {
            0 -> 1.0
            1 -> 0.0
            2 -> -1.0
            3 -> 0.0
            else -> cos(toRad(x))
        }
    }

    private fun tanAngle(x: Double): Double {
        if (isTanUndefined(x)) fail(ErrorCode.TAN_UNDEFINED, ErrorMessage.TAN)
        return when (quadrant(x)) {
            0, 2 -> 0.0
            else -> {
                val value = tan(toRad(x))
                if (!value.isFinite()) fail(ErrorCode.TAN_UNDEFINED, ErrorMessage.TAN)
                value
            }
        }
    }

    private fun fromRadExactAsin(x: Double): Double = when {
        x == 1.0 -> rightAngle()
        x == -1.0 -> -rightAngle()
        x == 0.0 -> 0.0
        else -> fromRad(asin(x))
    }

    private fun fromRadExactAcos(x: Double): Double = when {
        x == 1.0 -> 0.0
        x == 0.0 -> rightAngle()
        x == -1.0 -> straightAngle()
        else -> fromRad(acos(x))
    }

    private fun fromRadExactAtan(x: Double): Double = when {
        x == 1.0 -> halfRightAngle()
        x == -1.0 -> -halfRightAngle()
        x == 0.0 -> 0.0
        else -> fromRad(atan(x))
    }

    private fun rightAngle(): Double = when (config.angle) {
        AngleUnit.RAD -> PI / 2.0
        AngleUnit.DEG -> 90.0
        AngleUnit.GRAD -> 100.0
    }

    private fun straightAngle(): Double = when (config.angle) {
        AngleUnit.RAD -> PI
        AngleUnit.DEG -> 180.0
        AngleUnit.GRAD -> 200.0
    }

    private fun halfRightAngle(): Double = when (config.angle) {
        AngleUnit.RAD -> PI / 4.0
        AngleUnit.DEG -> 45.0
        AngleUnit.GRAD -> 50.0
    }

    private fun toRad(x: Double): Double = when (config.angle) {
        AngleUnit.RAD -> x
        AngleUnit.DEG -> x * PI / 180.0
        AngleUnit.GRAD -> x * PI / 200.0
    }

    private fun fromRad(x: Double): Double = when (config.angle) {
        AngleUnit.RAD -> x
        AngleUnit.DEG -> x * 180.0 / PI
        AngleUnit.GRAD -> x * 200.0 / PI
    }

    private fun fullTurn(): Double = when (config.angle) {
        AngleUnit.RAD -> 2.0 * PI
        AngleUnit.DEG -> 360.0
        AngleUnit.GRAD -> 400.0
    }

    private fun reducePositive(x: Double, period: Double): Double {
        if (!x.isFinite() || period == 0.0) return x
        var r = x % period
        if (r < 0.0) r += period
        if (r >= period) r -= period
        return r
    }

    private fun quadrant(x: Double): Int? {
        val full = fullTurn()
        val quarter = full / 4.0
        val r = reducePositive(x, full)
        val k = (r / quarter).roundToInt()
        val target = k * quarter
        if (!nearlyEqual(r, target) && !nearlyEqual(r, 0.0) && !nearlyEqual(abs(r - full), 0.0)) {
            return null
        }
        return ((k % 4) + 4) % 4
    }

    private fun isTanUndefined(x: Double): Boolean {
        val period = when (config.angle) {
            AngleUnit.RAD -> PI
            AngleUnit.DEG -> 180.0
            AngleUnit.GRAD -> 200.0
        }
        val odd = period / 2.0
        val k = (x - odd) / period
        return isNearInteger(k)
    }

    private fun isIntegerValue(x: Double): Boolean = isNearInteger(x)

    private fun isNearInteger(x: Double): Boolean {
        if (!x.isFinite()) return false
        val n = x.roundToLong().toDouble()
        return nearlyEqual(x, n)
    }

    private fun nearlyEqual(a: Double, b: Double): Boolean {
        val scale = max(1.0, max(abs(a), abs(b)))
        return abs(a - b) <= 1e-10 * scale
    }

    private fun factorial(n: Double): Double {
        if (!n.isFinite()) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        if (n < 0.0) fail(ErrorCode.FACTORIAL_NEGATIVE, ErrorMessage.FACT_NEG)
        if (n >= 171.0) {
            if (isFactorialInteger(n)) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
            fail(ErrorCode.DOMAIN, ErrorMessage.FACT)
        }
        if (!isIntegerValue(n)) fail(ErrorCode.DOMAIN, ErrorMessage.FACT)
        val k = n.roundToInt()
        var acc = 1.0
        for (i in 2..k) {
            acc *= i.toDouble()
            if (!acc.isFinite()) fail(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        }
        return acc
    }

    private fun isFactorialInteger(n: Double): Boolean {
        if (!n.isFinite()) return false
        if (n >= TWO_POW_53) return true
        return isIntegerValue(n)
    }

    private fun fail(code: String, message: String): Nothing = throw EngineError(code, message)
}

private class Lexer(private val src: String) {
    private var i = 0

    fun tokenize(): List<Token> {
        val tokens = ArrayList<Token>()
        while (i < src.length) {
            skipSpaces()
            if (i >= src.length) break
            val c = src[i]
            when {
                c.isDigit() || (c == '.' && peekNext().isDigit()) -> tokens += number()
                c == 'π' || c == '\u03C0' -> {
                    i++
                    tokens += Token(TokenKind.PI, "π")
                }
                c.isLetter() -> tokens += ident()
                c == '√' -> {
                    i++
                    tokens += Token(TokenKind.SQRT, "√")
                }
                c == '+' -> {
                    i++
                    tokens += Token(TokenKind.PLUS, "+")
                }
                c == '-' || c == '−' || c == '–' -> {
                    i++
                    tokens += Token(TokenKind.MINUS, "-")
                }
                c == '*' || c == '×' || c == '·' -> {
                    i++
                    tokens += Token(TokenKind.MUL, "*")
                }
                c == '/' || c == '÷' -> {
                    i++
                    tokens += Token(TokenKind.DIV, "/")
                }
                c == '^' -> {
                    i++
                    tokens += Token(TokenKind.POW, "^")
                }
                c == '%' -> {
                    i++
                    tokens += Token(TokenKind.PERCENT, "%")
                }
                c == '!' -> {
                    i++
                    tokens += Token(TokenKind.FACT, "!")
                }
                c == '(' -> {
                    i++
                    tokens += Token(TokenKind.LPAREN, "(")
                }
                c == ')' -> {
                    i++
                    tokens += Token(TokenKind.RPAREN, ")")
                }
                else -> throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
            }
        }
        tokens += Token(TokenKind.EOF, "")
        return tokens
    }

    private fun number(): Token {
        val sb = StringBuilder()
        while (i < src.length) {
            val c = src[i]
            when {
                c.isDigit() -> {
                    sb.append(c)
                    i++
                }
                isGroupingSpace(c) && nextSignificantIsDigit() -> i++
                else -> break
            }
        }
        if (i < src.length && src[i] == '.') {
            sb.append('.')
            i++
            while (i < src.length && src[i].isDigit()) {
                sb.append(src[i])
                i++
            }
        }
        if (i < src.length && src[i] == '.') {
            throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
        if (sb.isEmpty() || sb.toString() == ".") {
            throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
        return Token(TokenKind.NUMBER, sb.toString(), sb.toString().toDouble())
    }

    private fun ident(): Token {
        val known = longestKnownIdent()
        if (known != null) {
            val start = i
            i += known.length
            return Token(TokenKind.IDENT, src.substring(start, i))
        }
        val start = i
        while (i < src.length && isAsciiLetter(src[i])) i++
        if (i == start) {
            throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
        return Token(TokenKind.IDENT, src.substring(start, i))
    }

    private fun longestKnownIdent(): String? {
        var best: String? = null
        for (name in KNOWN_IDENTS) {
            if (best != null && name.length <= best.length) continue
            if (src.startsWith(name, i, ignoreCase = true)) best = name
        }
        return best
    }

    private fun skipSpaces() {
        while (i < src.length && src[i].isWhitespace()) i++
    }

    private fun peekNext(): Char = if (i + 1 < src.length) src[i + 1] else '\u0000'

    private fun nextSignificantIsDigit(): Boolean {
        var j = i + 1
        while (j < src.length && isGroupingSpace(src[j])) j++
        return j < src.length && src[j].isDigit()
    }

    private fun isGroupingSpace(c: Char): Boolean =
        c == ' ' || c == '\u00A0' || c == '\u202F' || c == '\u2009'
}

private class Parser(private val tokens: List<Token>) {
    private var i = 0
    private var nesting = 0

    fun parse(): Expr {
        val expr = expression()
        if (peek().kind != TokenKind.EOF) {
            throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
        return expr
    }

    private inline fun <T> nested(block: () -> T): T {
        if (nesting >= MAX_PARSE_DEPTH) {
            throw EngineError(ErrorCode.OVERFLOW, ErrorMessage.OVERFLOW)
        }
        nesting++
        try {
            return block()
        } finally {
            nesting--
        }
    }

    private fun expression(): Expr = add()

    private fun add(): Expr {
        var left = mul()
        while (true) {
            left = when (peek().kind) {
                TokenKind.PLUS -> {
                    advance()
                    Expr.Binary('+', left, mul())
                }
                TokenKind.MINUS -> {
                    advance()
                    Expr.Binary('-', left, mul())
                }
                else -> return left
            }
        }
    }

    private fun mul(): Expr {
        var left = unaryPower()
        while (true) {
            left = when {
                match(TokenKind.MUL) -> Expr.Binary('*', left, unaryPower())
                match(TokenKind.DIV) -> Expr.Binary('/', left, unaryPower())
                startsPrimary(peek().kind) -> Expr.Binary('*', left, unaryPower())
                else -> return left
            }
        }
    }

    private fun unaryPower(): Expr {
        var leadingNeg = 0
        while (true) {
            when (peek().kind) {
                TokenKind.MINUS -> {
                    advance()
                    leadingNeg++
                }
                TokenKind.PLUS -> advance()
                else -> break
            }
        }
        val factors = ArrayList<Expr>(4)
        factors += postfix()
        while (match(TokenKind.POW)) {
            var innerNeg = 0
            while (true) {
                when (peek().kind) {
                    TokenKind.MINUS -> {
                        advance()
                        innerNeg++
                    }
                    TokenKind.PLUS -> advance()
                    else -> break
                }
            }
            var exp = postfix()
            repeat(innerNeg) { exp = Expr.Neg(exp) }
            factors += exp
        }
        var acc = factors.last()
        for (i in factors.size - 2 downTo 0) {
            acc = Expr.Binary('^', factors[i], acc)
        }
        repeat(leadingNeg) { acc = Expr.Neg(acc) }
        return acc
    }

    private fun postfix(): Expr {
        var expr = primary()
        while (true) {
            expr = when (peek().kind) {
                TokenKind.FACT -> {
                    advance()
                    Expr.Fact(expr)
                }
                TokenKind.PERCENT -> {
                    advance()
                    Expr.Percent(expr)
                }
                else -> return expr
            }
        }
    }

    private fun primary(): Expr {
        val token = peek()
        return when (token.kind) {
            TokenKind.NUMBER -> {
                advance()
                Expr.Num(token.number)
            }
            TokenKind.PI -> {
                advance()
                Expr.Num(PI)
            }
            TokenKind.E -> {
                advance()
                Expr.Num(E)
            }
            TokenKind.SQRT -> {
                advance()
                nested { Expr.Sqrt(unaryPower()) }
            }
            TokenKind.IDENT -> {
                advance()
                val name = token.text.lowercase()
                if (name == "e") return Expr.Num(E)
                if (name == "pi" || name == "π") return Expr.Num(PI)
                expect(TokenKind.LPAREN)
                val arg = nested { expression() }
                expect(TokenKind.RPAREN)
                Expr.Call(name, arg)
            }
            TokenKind.LPAREN -> {
                advance()
                val inner = nested { expression() }
                expect(TokenKind.RPAREN)
                inner
            }
            else -> throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        }
    }

    private fun startsPrimary(kind: TokenKind): Boolean = when (kind) {
        TokenKind.NUMBER, TokenKind.IDENT, TokenKind.LPAREN, TokenKind.PI, TokenKind.E, TokenKind.SQRT -> true
        else -> false
    }

    private fun peek(): Token = tokens.getOrElse(i) { tokens.last() }

    private fun advance(): Token = tokens[i++]

    private fun match(kind: TokenKind): Boolean {
        if (peek().kind == kind) {
            i++
            return true
        }
        return false
    }

    private fun expect(kind: TokenKind): Token {
        if (peek().kind != kind) throw EngineError(ErrorCode.SYNTAX, ErrorMessage.SYNTAX)
        return advance()
    }
}
