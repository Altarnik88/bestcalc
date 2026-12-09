package com.altarnik88.calculator.ui.calculator

internal fun expressionCaretVisible(expression: String, focused: Boolean): Boolean =
    expression.isNotEmpty() || focused

internal fun idleResultTitle(result: String, expression: String = ""): String =
    when {
        result.isNotEmpty() -> result
        expression.isBlank() -> "0"
        else -> ""
    }
