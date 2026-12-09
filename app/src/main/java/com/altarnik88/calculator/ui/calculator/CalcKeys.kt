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

internal val FunctionKeys: List<List<CalcKey>> = listOf(
    listOf(k("sin", "sin("), k("cos", "cos("), k("tan", "tan(")),
    listOf(k("asn", "asn("), k("acs", "acs("), k("atn", "atn(")),
    listOf(k("ln", "ln("), k("lg", "lg("), k("√", "√(")),
    listOf(k("π"), k("e"), k("!")),
)

internal val TabletKeys: List<List<CalcKey>> = listOf(
    listOf(
        k("sin", "sin("), k("cos", "cos("), k("tan", "tan("),
        k("^"), k("7"), k("8"), k("9"), k("÷"),
    ),
    listOf(
        k("asn", "asn("), k("acs", "acs("), k("atn", "atn("),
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

private val TRIG_IN_EXPRESSION = Regex("(?<![A-Za-z])(?:sin|cos|tan|asn|acs|atn)(?![A-Za-z])")
