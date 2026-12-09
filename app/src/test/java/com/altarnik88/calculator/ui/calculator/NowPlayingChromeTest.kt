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
class NowPlayingChromeTest {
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
    fun idleResultTitleIsEmDash() {
        assertEquals("—", idleResultTitle(""))
        assertEquals("—", idleResultTitle("", ""))
        assertFalse(idleResultTitle("") == "0")
    }

    @Test
    fun incompleteExpressionDoesNotFakeIdleZero() {
        assertEquals("", idleResultTitle("", "1+"))
        assertEquals("", idleResultTitle("", "sin("))
        assertFalse(idleResultTitle("", "1+") == "0")
        assertFalse(idleResultTitle("", "1+") == "—")
    }

    @Test
    fun computedResultTitlePassesThrough() {
        assertEquals("3.14", idleResultTitle("3.14"))
        assertEquals("3.14", idleResultTitle("3.14", "1+2.14"))
    }

    @Test
    fun emptyResultWellUsesEmDashNotZero() {
        assertEquals("—", idleResultTitle(""))
        assertTrue(idleResultTitle("").contains("—"))
        assertFalse(idleResultTitle("") == "0")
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
