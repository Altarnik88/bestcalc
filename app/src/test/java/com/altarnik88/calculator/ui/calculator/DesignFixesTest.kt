package com.altarnik88.calculator.ui.calculator

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for the bugs fixed in the design/own-identity pass. */
class DesignFixesTest {

    @Test
    fun trigSpotlightRecognisesFullFunctionNames() {
        // The function deck now inserts asin( / acos( / atan(; the angle tag must still light up.
        assertTrue(expressionHasTrig("asin(0.5)"))
        assertTrue(expressionHasTrig("2×acos(1)"))
        assertTrue(expressionHasTrig("atan(1)+1"))
        assertTrue(expressionHasTrig("arcsin(1)"))
        assertFalse(expressionHasTrig("ln(2)+lg(3)"))
    }

    @Test
    fun functionDeckShowsReadableNamesAndInsertsEngineTokens() {
        val labels = FunctionKeys.flatten().map { it.label }
        assertTrue(labels.containsAll(listOf("asin", "acos", "atan")))
        assertFalse(labels.any { it in setOf("asn", "acs", "atn") })
        FunctionKeys.flatten().filter { it.label.length > 1 }.forEach {
            assertEquals(it.label + "(", it.insert)
        }
        assertEquals(2, FunctionKeys.size)
        assertTrue(FunctionKeys.all { it.size == 6 })
    }

    @Test
    fun caretXAddsWhereTheTextBoxWasPlaced() {
        // Old code guessed the offset from widths and drew the caret left of the text.
        val rect = Rect(120f, 0f, 122f, 30f)
        assertEquals(420f, caretXInField(rect, innerX = 300f))
        assertEquals(300f, caretXInField(null, innerX = 300f))
    }

    @Test
    fun scrollKeepsCaretVisible() {
        // content 1000, view 400. Reverse scrolling: value 0 shows [600, 1000].
        assertEquals(0, scrollToShowCaret(caretX = 900f, contentW = 1000f, viewW = 400f, current = 0f, pad = 20f))
        // caret at 100 is hidden; we must scroll so it sits 20 px from the left edge.
        val v = scrollToShowCaret(caretX = 100f, contentW = 1000f, viewW = 400f, current = 0f, pad = 20f)
        val left = 1000f - 400f - v
        assertEquals(80f, left, 0.5f)
        // never beyond bounds
        assertEquals(600, scrollToShowCaret(caretX = 0f, contentW = 1000f, viewW = 400f, current = 0f, pad = 20f))
        assertEquals(0, scrollToShowCaret(caretX = 50f, contentW = 300f, viewW = 400f, current = 0f, pad = 20f))
    }

    @Test
    fun keyKindsGiveClearHierarchy() {
        assertEquals(KeyKind.Equals, keyKindOf("="))
        listOf("+", "−", "×", "÷").forEach { assertEquals(KeyKind.Operator, keyKindOf(it)) }
        listOf("0", "5", "9", ".").forEach { assertEquals(KeyKind.Digit, keyKindOf(it)) }
        listOf("^", "%", "(", ")", "sin", "π").forEach { assertEquals(KeyKind.Function, keyKindOf(it)) }
    }

    @Test
    fun emptyDisplayPlaceholderHasNoLongDash() {
        assertEquals("0", idleResultTitle("", ""))
        assertFalse(idleResultTitle("", "").contains("—"))
    }
}
