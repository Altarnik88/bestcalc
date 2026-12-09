package com.altarnik88.calculator.engine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.fail

class EngineHostileAuditTest {
    private val cfg = EvalConfig(AngleUnit.RAD, 6)

    @Test
    fun evaluateNeverThrowsOnMaxUiNestedParens() {
        val n = 2047
        val expr = "(".repeat(n) + "1" + ")".repeat(n)
        assertTrue(expr.length <= 4096)
        assertDeepNestingErr(mustNotThrow(expr, cfg))
    }

    @Test
    fun evaluateDeepParenthesesReturnsErrWithoutThrowing() {
        val expr = "(".repeat(200) + "1" + ")".repeat(200)
        assertDeepNestingErr(mustNotThrow(expr, cfg))
    }

    @Test
    fun evaluateUnaryMinusPowerIsNegativeFour() {
        val result = mustNotThrow("-2^2", cfg)
        assertTrue(result is EvalResult.Ok, "got $result")
        assertEquals(-4.0, (result as EvalResult.Ok).value, 0.0)
    }

    private fun mustNotThrow(expr: String, config: EvalConfig): EvalResult {
        return try {
            evaluate(expr, config)
        } catch (t: Throwable) {
            fail("evaluate threw ${t::class.simpleName}: ${t.message}")
        }
    }

    private fun assertDeepNestingErr(result: EvalResult) {
        assertTrue(result is EvalResult.Err, "deep nesting must be Err, got $result")
        val err = result as EvalResult.Err
        assertTrue(
            err.code == ErrorCode.OVERFLOW || err.code == ErrorCode.SYNTAX,
            "deep nesting code must be OVERFLOW or SYNTAX, got ${err.code}",
        )
        assertTrue(err.message.isNotBlank(), "Russian message required")
        assertTrue(
            err.message.any { it in '\u0400'..'\u04FF' },
            "message must be Russian, got <${err.message}>",
        )
    }
}
