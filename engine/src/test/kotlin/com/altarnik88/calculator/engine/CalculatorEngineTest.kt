package com.altarnik88.calculator.engine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.util.stream.Stream

class CalculatorEngineTest {
    private val six = EvalConfig(angle = AngleUnit.RAD, maxFractionDigits = 6)
    private val five = EvalConfig(angle = AngleUnit.RAD, maxFractionDigits = 5)

    @Test
    fun longExpressionWithFactorial() {
        val result = ok("170 + (94.35 - 12.8) * 4!", six)
        assertEquals(2127.2, result.value, 1e-9)
        assertEquals("2 127.2", result.formatted)
    }

    @Test
    fun percentOfBaseOnSubtract() {
        val result = ok("7299 - 25%", six)
        assertEquals(5474.25, result.value, 1e-9)
        assertEquals("5 474.25", result.formatted)
    }

    @Test
    fun percentOfGroupedAddend() {
        val result = ok("8499 - (15 + 2.6)%", six)
        assertEquals(7003.176, result.value, 1e-9)
        assertEquals("7 003.176", result.formatted)
    }

    @Test
    fun log10OfRatioAtFiveDigits() {
        val result = ok("lg(12.4 / 6)", five)
        assertEquals(0.31527, result.value, 5e-6)
        assertEquals("0.31527", result.formatted)
    }

    @Test
    fun simpleProduct() {
        val result = ok("0.79 * 3", six)
        assertEquals(2.37, result.value, 1e-9)
        assertEquals("2.37", result.formatted)
    }

    @Test
    fun evaluateUnaryMinusPowerIsNegativeFour() {
        val result = evaluate("-2^2", six)
        assertTrue(result is EvalResult.Ok, "expected Ok for <-2^2>, got $result")
        assertEquals(-4.0, (result as EvalResult.Ok).value, 0.0)
    }

    @Test
    fun operationsAndConstants() {
        assertEquals(7.0, ok("1+2*3", six).value, 1e-9)
        assertEquals(1.0, ok("(8 − 2) ÷ 3 − 1", six).value, 1e-9)
        assertEquals(8.0, ok("2^3", six).value, 1e-9)
        assertEquals(-4.0, ok("-2^2", six).value, 1e-9)
        assertEquals(512.0, ok("2^3^2", six).value, 1e-9)
        assertEquals(162.0, ok("200-10%-10%", six).value, 1e-9)
        assertEquals(14.0, ok("2(3+4)", six).value, 1e-9)
        assertEquals(0.25, ok("25%", six).value, 1e-9)
        assertEquals(20.0, ok("200 × 10%", six).value, 1e-9)
        assertEquals(2000.0, ok("200 ÷ 10%", six).value, 1e-9)
        assertEquals(24.0, ok("4!", six).value, 1e-9)
        assertEquals(3.0, ok("sqrt(9)", six).value, 1e-9)
        assertEquals(4.0, ok("√(16)", six).value, 1e-9)
        assertEquals(3.0, ok("√9", six).value, 1e-9)
        assertEquals(kotlin.math.PI, ok("π", six).value, 1e-12)
        assertEquals(kotlin.math.E, ok("e", six).value, 1e-12)
        assertEquals(0.0, ok("ln(1)", six).value, 1e-12)
        assertEquals(2.0, ok("lg(100)", six).value, 1e-12)
        assertEquals(2.0, ok("log(100)", six).value, 1e-12)
        assertEquals(1.0, ok("sin(π/2)", six).value, 1e-9)
        assertEquals(-1.0, ok("cos(π)", six).value, 1e-9)
        assertEquals(0.0, ok("tan(0)", six).value, 1e-9)
        assertEquals(kotlin.math.PI / 2, ok("asn(1)", six).value, 1e-9)
        assertEquals(0.0, ok("acs(1)", six).value, 1e-9)
        assertEquals(0.0, ok("atn(0)", six).value, 1e-9)
        assertEquals(kotlin.math.PI / 2, ok("asin(1)", six).value, 1e-9)
        assertEquals(0.0, ok("acos(1)", six).value, 1e-9)
        assertEquals(0.0, ok("atan(0)", six).value, 1e-9)
    }

    @Test
    fun implicitMultiplicationWithPi() {
        val result = ok("16.297 × sin(1.2π)", six)
        assertEquals(-9.579136, result.value, 1e-6)
        assertEquals("-9.579136", result.formatted)
    }

    @Test
    fun groupedThousandsInInput() {
        val result = ok("8 499 − (15 + 2.6)%", six)
        assertEquals(7003.176, result.value, 1e-9)
        assertEquals("7 003.176", result.formatted)
    }

    @Test
    fun angleModes() {
        val deg = EvalConfig(AngleUnit.DEG, 6)
        val grad = EvalConfig(AngleUnit.GRAD, 6)
        assertEquals(1.0, ok("sin(90)", deg).value, 1e-9)
        assertEquals(1.0, ok("sin(100)", grad).value, 1e-9)
        assertEquals(90.0, ok("asn(1)", deg).value, 1e-9)
        assertEquals(100.0, ok("asn(1)", grad).value, 1e-9)
    }

    @Test
    fun domainErrorsAreRussian() {
        err("1/0", six, ErrorCode.DIVISION_BY_ZERO, "ноль")
        err("√(-1)", six, ErrorCode.DOMAIN, "отрицательн")
        err("lg(0)", six, ErrorCode.DOMAIN, "Логарифм")
        err("asn(2)", six, ErrorCode.DOMAIN, "Арксинус")
        err("tan(90)", EvalConfig(AngleUnit.DEG, 6), ErrorCode.TAN_UNDEFINED, "Тангенс")
    }

    @Test
    fun previewIncompleteDoesNotThrow() {
        val result = preview("sin(", six)
        assertTrue(result is EvalResult.Err, "preview of incomplete input must be Err, got $result")
        val err = result as EvalResult.Err
        assertEquals(ErrorCode.SYNTAX, err.code)
        assertTrue(err.message.isNotBlank())
        assertTrue(err.message.contains("выражение"))
    }

    @Test
    fun formatNumberUsesSpaceThousandsAndDot() {
        assertEquals("2 127.2", formatNumber(2127.2, 6))
        assertEquals("7 003.176", formatNumber(7003.176, 6))
        assertEquals("0.31527", formatNumber(0.31527, 5))
        assertEquals("-9.579136", formatNumber(-9.579136, 6))
    }

    @Test
    fun implicitMulConstantETimesPi() {
        val result = ok("eπ", six)
        assertEquals(kotlin.math.E * kotlin.math.PI, result.value, 1e-12)
    }

    @Test
    fun implicitMulConstantETimesSin() {
        val result = ok("esin(0)", six)
        assertEquals(0.0, result.value, 1e-12)
    }

    @Test
    fun secondDecimalIsSyntax() {
        err("1.2.3", six, ErrorCode.SYNTAX, "выражение")
        err("1..2", six, ErrorCode.SYNTAX, "выражение")
    }

    @Test
    fun evaluateLongPlusChainDoesNotThrow() {
        val expr = "1" + "+1".repeat(400)
        val result = try {
            evaluate(expr, six)
        } catch (t: Throwable) {
            throw AssertionError("evaluate threw ${t::class.simpleName}: ${t.message}", t)
        }
        assertTrue(result is EvalResult.Ok || result is EvalResult.Err, "got $result")
        if (result is EvalResult.Ok) {
            assertEquals(401.0, result.value, 1e-9)
        }
    }

    @Test
    fun factorial171IsOverflow() {
        err("171!", six, ErrorCode.OVERFLOW, "Переполн")
    }

    @Test
    fun expressionLongerThan4096IsSyntax() {
        val expr = "1".repeat(4097)
        val result = try {
            evaluate(expr, six)
        } catch (t: Throwable) {
            throw AssertionError("evaluate threw ${t::class.simpleName}: ${t.message}", t)
        }
        assertTrue(result is EvalResult.Err, "expected SYNTAX for length 4097, got $result")
        assertEquals(ErrorCode.SYNTAX, (result as EvalResult.Err).code)
    }

    @Test
    fun referenceFixtureLoadsEveryCase() {
        val cases = loadReferenceCases()
        val raw = referenceCasesText()
        val declared = Regex("\"id\"\\s*:").findAll(raw).count()
        assertEquals(declared, cases.size)
        assertTrue(cases.size >= 231, "expected the full reference fixture, got ${cases.size}")
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("referenceCases")
    fun referenceCase(
        id: String,
        expr: String,
        angle: AngleUnit,
        digits: Int,
        expectOk: Boolean,
        expectValue: Double?,
        expectCode: String?,
    ) {
        val config = EvalConfig(angle = angle, maxFractionDigits = digits)
        val result = evaluate(expr, config)
        if (expectOk) {
            assertTrue(result is EvalResult.Ok, "$id: expected Ok for <$expr>, got $result")
            val ok = result as EvalResult.Ok
            val expected = expectValue!!
            assertEquals(
                formatNumber(expected, digits),
                ok.formatted,
                "$id: formatted mismatch for <$expr> actual=${ok.value}",
            )
        } else {
            assertTrue(result is EvalResult.Err, "$id: expected Err($expectCode) for <$expr>, got $result")
            val err = result as EvalResult.Err
            assertEquals(expectCode, err.code, "$id: code for <$expr>")
            assertTrue(err.message.isNotBlank(), "$id: Russian message required")
        }
        if (!expectOk && expectCode == ErrorCode.SYNTAX) {
            val previewed = preview(expr, config)
            assertTrue(previewed is EvalResult.Err, "$id: preview must not throw and must be Err")
            assertEquals(ErrorCode.SYNTAX, (previewed as EvalResult.Err).code)
        }
    }

    private fun ok(expr: String, config: EvalConfig): EvalResult.Ok {
        val result = evaluate(expr, config)
        assertTrue(result is EvalResult.Ok, "expected Ok for <$expr>, got $result")
        return result as EvalResult.Ok
    }

    private fun err(expr: String, config: EvalConfig, code: String, messagePart: String) {
        val result = evaluate(expr, config)
        assertTrue(result is EvalResult.Err, "expected Err for <$expr>, got $result")
        val err = result as EvalResult.Err
        assertEquals(code, err.code)
        assertTrue(
            err.message.contains(messagePart, ignoreCase = true),
            "message <${err.message}> should contain <$messagePart>",
        )
    }

    companion object {
        @JvmStatic
        fun referenceCases(): Stream<Arguments> =
            loadReferenceCases().stream().map { c ->
                Arguments.of(c.id, c.expr, c.angle, c.digits, c.ok, c.value, c.code)
            }
    }
}

private data class RefCase(
    val id: String,
    val expr: String,
    val angle: AngleUnit,
    val digits: Int,
    val ok: Boolean,
    val value: Double?,
    val code: String?,
)

private fun referenceCasesText(): String {
    val stream = CalculatorEngineTest::class.java.getResourceAsStream("/reference-cases.json")
        ?: error("missing test resource /reference-cases.json")
    return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
}

@Suppress("UNCHECKED_CAST")
private fun loadReferenceCases(): List<RefCase> {
    val root = MiniJson(referenceCasesText()).parse() as Map<*, *>
    val cases = root["cases"] as List<*>
    return cases.map { raw ->
        val c = raw as Map<*, *>
        val expect = c["expect"] as Map<*, *>
        RefCase(
            id = c["id"] as String,
            expr = c["expr"] as String,
            angle = AngleUnit.valueOf(c["angle"] as String),
            digits = jsonInt(c["digits"]),
            ok = expect["ok"] as Boolean,
            value = expect["value"] as Double?,
            code = expect["code"] as String?,
        )
    }
}

private fun jsonInt(value: Any?): Int = when (value) {
    is Int -> value
    is Long -> value.toInt()
    is Double -> value.toInt()
    else -> error("digits $value")
}

private class MiniJson(private val s: String) {
    private var i = 0

    fun parse(): Any? = value()

    private fun skip() {
        while (i < s.length && s[i].isWhitespace()) i++
    }

    private fun value(): Any? {
        skip()
        check(i < s.length) { "eof" }
        return when (s[i]) {
            '{' -> obj()
            '[' -> arr()
            '"' -> str()
            't' -> {
                expectLit("true")
                true
            }
            'f' -> {
                expectLit("false")
                false
            }
            'n' -> {
                expectLit("null")
                null
            }
            else -> num()
        }
    }

    private fun obj(): Map<String, Any?> {
        expectLit("{")
        val m = linkedMapOf<String, Any?>()
        skip()
        if (s[i] == '}') {
            i++
            return m
        }
        while (true) {
            skip()
            val k = str()
            skip()
            expectLit(":")
            m[k] = value()
            skip()
            when (s[i]) {
                ',' -> i++
                '}' -> {
                    i++
                    return m
                }
                else -> error("object at $i")
            }
        }
    }

    private fun arr(): List<Any?> {
        expectLit("[")
        val a = ArrayList<Any?>()
        skip()
        if (s[i] == ']') {
            i++
            return a
        }
        while (true) {
            a += value()
            skip()
            when (s[i]) {
                ',' -> i++
                ']' -> {
                    i++
                    return a
                }
                else -> error("array at $i")
            }
        }
    }

    private fun str(): String {
        expectLit("\"")
        val sb = StringBuilder()
        while (i < s.length) {
            when (val c = s[i++]) {
                '"' -> return sb.toString()
                '\\' -> {
                    val e = s[i++]
                    sb.append(
                        when (e) {
                            '"' -> '"'
                            '\\' -> '\\'
                            '/' -> '/'
                            'b' -> '\b'
                            'f' -> '\u000c'
                            'n' -> '\n'
                            'r' -> '\r'
                            't' -> '\t'
                            'u' -> {
                                val hex = s.substring(i, i + 4)
                                i += 4
                                hex.toInt(16).toChar()
                            }
                            else -> e
                        },
                    )
                }
                else -> sb.append(c)
            }
        }
        error("unterminated string")
    }

    private fun num(): Double {
        val start = i
        if (s[i] == '-') i++
        while (i < s.length && s[i] in '0'..'9') i++
        if (i < s.length && s[i] == '.') {
            i++
            while (i < s.length && s[i] in '0'..'9') i++
        }
        if (i < s.length && (s[i] == 'e' || s[i] == 'E')) {
            i++
            if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
            while (i < s.length && s[i] in '0'..'9') i++
        }
        return s.substring(start, i).toDouble()
    }

    private fun expectLit(t: String) {
        skip()
        check(s.startsWith(t, i)) { "expected $t at $i" }
        i += t.length
    }
}
