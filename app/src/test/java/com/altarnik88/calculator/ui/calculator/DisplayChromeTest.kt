package com.altarnik88.calculator.ui.calculator

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.altarnik88.calculator.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class DisplayChromeTest {
    @Test
    fun idleEmptyExpressionHidesCaret() {
        assertFalse(expressionCaretVisible(expression = "", focused = false))
    }

    @Test
    fun focusedEmptyExpressionShowsCaret() {
        assertTrue(expressionCaretVisible(expression = "", focused = true))
    }

    @Test
    fun nonEmptyExpressionShowsCaretWhileEditing() {
        assertTrue(expressionCaretVisible(expression = "1+2", focused = false))
    }

    @Test
    fun idleResultTitleIsMutedZero() {
        // Empty display shows a placeholder "0" drawn in the muted colour (no long dash).
        assertEquals("0", idleResultTitle(""))
        assertEquals("0", idleResultTitle("", ""))
    }

    @Test
    fun incompleteExpressionDoesNotFakeIdleZero() {
        assertEquals("", idleResultTitle("", "1+"))
        assertEquals("", idleResultTitle("", "sin("))
        assertFalse(idleResultTitle("", "1+") == "0")
    }

    @Test
    fun computedResultTitlePassesThrough() {
        assertEquals("3.14", idleResultTitle("3.14"))
        assertEquals("3.14", idleResultTitle("3.14", "1+2.14"))
    }

    @Test
    fun emptyResultWellHasNoLongDash() {
        assertFalse(idleResultTitle("").contains("—"))
    }

    @Test
    fun idleHintStartsWithFirstLetters() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val hint = context.getString(R.string.idle_expression_hint)
        assertTrue(hint.startsWith("Введите"))
        assertFalse(hint.startsWith("ите"))
    }

    @Test
    fun cursorRectIgnoredWhenLayoutMissingOrCaretOutOfRange() {
        assertEquals(null, cursorRectOrNull(null, "1+2", 1))
        assertEquals(null, cursorRectOrNull(null, "", 0))
    }
}
