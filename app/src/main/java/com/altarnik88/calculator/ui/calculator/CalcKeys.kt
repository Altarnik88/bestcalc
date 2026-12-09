package com.altarnik88.calculator.ui.calculator

internal data class CalcKey(
    val label: String,
    val insert: String? = label,
    val isEquals: Boolean = false,
)

internal fun k(label: String, insert: String = label) = CalcKey(label, insert)

internal val EqualsCalcKey = CalcKey("=", insert = null, isEquals = true)

internal val PhoneKeys: List<List<CalcKey>> = listOf(
    listOf(k("^"), k("7"), k("8"), k("9"), k("÷")),
    listOf(k("%"), k("4"), k("5"), k("6"), k("×")),
    listOf(k("("), k("1"), k("2"), k("3"), k("−")),
    listOf(k(")"), k("."), k("0"), EqualsCalcKey, k("+")),
)

/** Compact two-row function deck shown above the keypad. Full names, no cryptic asn/acs/atn. */
internal val FunctionKeys: List<List<CalcKey>> = listOf(
    listOf(k("sin", "sin("), k("cos", "cos("), k("tan", "tan("), k("ln", "ln("), k("lg", "lg("), k("√", "√(")),
    listOf(k("asin", "asin("), k("acos", "acos("), k("atan", "atan("), k("π"), k("e"), k("!")),
)

internal val TabletKeys: List<List<CalcKey>> = listOf(
    listOf(
        k("sin", "sin("), k("cos", "cos("), k("tan", "tan("),
        k("^"), k("7"), k("8"), k("9"), k("÷"),
    ),
    listOf(
        k("asin", "asin("), k("acos", "acos("), k("atan", "atan("),
        k("%"), k("4"), k("5"), k("6"), k("×"),
    ),
    listOf(
        k("ln", "ln("), k("lg", "lg("), k("√", "√("),
        k("("), k("1"), k("2"), k("3"), k("−"),
    ),
    listOf(
        k("π"), k("e"), k("!"),
        k(")"), k("."), k("0"), EqualsCalcKey, k("+"),
    ),
)

internal fun expressionHasTrig(expression: String): Boolean =
    TRIG_IN_EXPRESSION.containsMatchIn(expression)

private val TRIG_IN_EXPRESSION =
    Regex("(?<![A-Za-z])(?:sin|cos|tan|asin|acos|atan|asn|acs|atn|arcsin|arccos|arctan)(?![A-Za-z])")
