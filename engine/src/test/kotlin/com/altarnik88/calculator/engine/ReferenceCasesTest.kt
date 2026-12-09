package com.altarnik88.calculator.engine

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import kotlin.math.abs
import kotlin.math.max

class ReferenceCasesTest {
    @Test
    fun allReferenceCases() {
        val cases = loadReferenceCases()
        assertTrue(cases.size == 231, "expected 231 reference cases, got ${cases.size}")
        val failures = ArrayList<String>()
        for (c in cases) {
            val angle = when (c.angle.uppercase()) {
                "DEG" -> AngleUnit.DEG
                "GRAD" -> AngleUnit.GRAD
                else -> AngleUnit.RAD
            }
            val config = EvalConfig(angle = angle, maxFractionDigits = c.digits)
            val result = try {
                evaluate(c.expr, config)
            } catch (t: Throwable) {
                failures += "${c.id}: threw ${t::class.simpleName}: ${t.message}"
                continue
            }
            if (c.ok) {
                if (result !is EvalResult.Ok) {
                    failures += "${c.id}: expected Ok ${c.value} for <${c.expr}>, got $result"
                    continue
                }
                val expected = c.value ?: continue
                if (!closeEnough(result.value, expected, c.digits)) {
                    failures += "${c.id}: <${c.expr}> expected $expected got ${result.value}"
                }
            } else {
                if (result !is EvalResult.Err) {
                    failures += "${c.id}: expected Err ${c.code} for <${c.expr}>, got $result"
                    continue
                }
                val wanted = c.code ?: continue
                if (!codesMatch(result.code, wanted)) {
                    failures += "${c.id}: <${c.expr}> expected code $wanted got ${result.code}"
                }
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n", prefix = "${failures.size} failed:\n"))
    }

    private fun closeEnough(actual: Double, expected: Double, digits: Int): Boolean {
        val diff = abs(actual - expected)
        val display = 0.51 * Math.pow(10.0, -digits.toDouble())
        return diff <= max(5e-6, display)
    }

    private fun codesMatch(actual: String, expected: String): Boolean {
        if (actual == expected) return true
        val aliases = mapOf(
            "DIV_ZERO" to "DIVISION_BY_ZERO",
            "DIVISION_BY_ZERO" to "DIVISION_BY_ZERO",
            "DOMAIN" to "DOMAIN",
            "SYNTAX" to "SYNTAX",
            "OVERFLOW" to "OVERFLOW",
            "FACTORIAL_NEGATIVE" to "FACTORIAL_NEGATIVE",
            "TAN_UNDEFINED" to "TAN_UNDEFINED",
            "ZERO_TO_NEGATIVE" to "ZERO_TO_NEGATIVE",
        )
        return aliases[actual] == expected
    }

    private data class Case(
        val id: String,
        val expr: String,
        val angle: String,
        val digits: Int,
        val ok: Boolean,
        val value: Double?,
        val code: String?,
    )

    private fun loadReferenceCases(): List<Case> {
        val stream = javaClass.getResourceAsStream("/reference-cases.json")
            ?: error("missing test resource /reference-cases.json")
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JsonMini(text).parseObject()
        val raw = root["cases"] as List<*>
        return raw.map { item ->
            @Suppress("UNCHECKED_CAST")
            val o = item as Map<String, Any?>
            val expect = o["expect"] as Map<String, Any?>
            val ok = expect["ok"] as Boolean
            Case(
                id = o["id"] as String,
                expr = o["expr"] as String,
                angle = o["angle"] as String,
                digits = (o["digits"] as Number).toInt(),
                ok = ok,
                value = (expect["value"] as? Number)?.toDouble(),
                code = expect["code"] as? String,
            )
        }
    }
}

private class JsonMini(private val s: String) {
    private var i = 0

    fun parseObject(): Map<String, Any?> {
        skip()
        expect('{')
        val out = LinkedHashMap<String, Any?>()
        skip()
        if (peek() == '}') {
            i++
            return out
        }
        while (true) {
            skip()
            val key = parseString()
            skip()
            expect(':')
            skip()
            out[key] = parseValue()
            skip()
            when (peek()) {
                ',' -> i++
                '}' -> {
                    i++
                    return out
                }
                else -> error("json object at $i")
            }
        }
    }

    private fun parseArray(): List<Any?> {
        expect('[')
        val out = ArrayList<Any?>()
        skip()
        if (peek() == ']') {
            i++
            return out
        }
        while (true) {
            skip()
            out += parseValue()
            skip()
            when (peek()) {
                ',' -> i++
                ']' -> {
                    i++
                    return out
                }
                else -> error("json array at $i")
            }
        }
    }

    private fun parseValue(): Any? {
        skip()
        return when (peek()) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't' -> {
                consume("true")
                true
            }
            'f' -> {
                consume("false")
                false
            }
            'n' -> {
                consume("null")
                null
            }
            '-', in '0'..'9' -> parseNumber() // numbers including negatives
            else -> error("json value at $i ${peek()}")
        }
    }

    private fun parseString(): String {
        expect('"')
        val sb = StringBuilder()
        while (i < s.length) {
            val c = s[i++]
            when (c) {
                '"' -> return sb.toString()
                '\\' -> {
                    val n = s[i++]
                    sb.append(
                        when (n) {
                            '"' -> '"'
                            '\\' -> '\\'
                            '/' -> '/'
                            'b' -> '\b'
                            'f' -> '\u000C'
                            'n' -> '\n'
                            'r' -> '\r'
                            't' -> '\t'
                            'u' -> s.substring(i, i + 4).toInt(16).toChar().also { i += 4 }
                            else -> n
                        },
                    )
                }
                else -> sb.append(c)
            }
        }
        error("unterminated string")
    }

    private fun parseNumber(): Number {
        val start = i
        if (peek() == '-') i++
        while (i < s.length && s[i] in '0'..'9') i++
        var isFloat = false
        if (i < s.length && s[i] == '.') {
            isFloat = true
            i++
            while (i < s.length && s[i] in '0'..'9') i++
        }
        if (i < s.length && (s[i] == 'e' || s[i] == 'E')) {
            isFloat = true
            i++
            if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
            while (i < s.length && s[i] in '0'..'9') i++
        }
        val raw = s.substring(start, i)
        return if (isFloat) raw.toDouble() else raw.toLong().let { if (it in Int.MIN_VALUE..Int.MAX_VALUE) it.toInt() else it }
    }

    private fun skip() {
        while (i < s.length) {
            when (s[i]) {
                ' ', '\n', '\r', '\t' -> i++
                else -> return
            }
        }
    }

    private fun peek(): Char = if (i < s.length) s[i] else '\u0000'

    private fun expect(c: Char) {
        if (peek() != c) error("expected $c at $i")
        i++
    }

    private fun consume(word: String) {
        if (!s.startsWith(word, i)) error("expected $word at $i")
        i += word.length
    }
}
