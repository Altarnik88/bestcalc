package com.altarnik88.calculator.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// "Линейка" palette: night ink, ivory legends, signal yellow equals, coral operators.
// Named after a slide rule: hairline cursor (caret), scale ticks, engraved legends.

val InkNight = Color(0xFF0F1726)
val InkPanel = Color(0xFF16233A)
val InkKey = Color(0xFF1E2A3F)
val InkEdge = Color(0xFF0A101B)
val InkRaised = Color(0xFF243350)
val Ivory = Color(0xFFF3EEE2)
val Mist = Color(0xFF9AA6BD)
val Signal = Color(0xFFFFC93C)
val SignalEdge = Color(0xFFC9951A)
val Coral = Color(0xFFFF7A5C)
val CoralKey = Color(0xFF3A1F2A)
val CoralEdge = Color(0xFF22121A)
val Cursor = Color(0xFFFF5A3C)
val ErrorDark = Color(0xFFFF6B5E)

val Paper = Color(0xFFF6F1E7)
val PaperPanel = Color(0xFFECE5D6)
val PaperKey = Color(0xFFFFFFFF)
val PaperEdge = Color(0xFFDDD3C0)
val PaperRaised = Color(0xFFE3DACA)
val InkText = Color(0xFF141B2B)
val Slate = Color(0xFF5B6478)
val SignalLight = Color(0xFFFFC12E)
val SignalEdgeLight = Color(0xFFD9961A)
val Rust = Color(0xFFB4531E)
val CoralDeep = Color(0xFFD63E22)
val CoralKeyLight = Color(0xFFFFE1D8)
val CoralEdgeLight = Color(0xFFF2BFAF)
val CursorLight = Color(0xFFE5452A)
val ErrorLight = Color(0xFFC62828)
val Scrim = Color(0xFF000000)

@Immutable
data class KeyColors(val container: Color, val content: Color, val edge: Color)

@Immutable
data class CalcPalette(
    val digit: KeyColors,
    val function: KeyColors,
    val operator: KeyColors,
    val equals: KeyColors,
    val accent: Color,
    val accentContainer: Color,
    val cursor: Color,
    val tick: Color,
    val danger: Color,
    val muted: Color,
)

val DarkPalette = CalcPalette(
    digit = KeyColors(InkKey, Ivory, InkEdge),
    function = KeyColors(InkPanel, Color(0xFFA9BCDF), InkEdge),
    operator = KeyColors(CoralKey, Coral, CoralEdge),
    equals = KeyColors(Signal, InkNight, SignalEdge),
    accent = Signal,
    accentContainer = InkPanel,
    cursor = Cursor,
    tick = Color(0xFF34445F),
    danger = Cursor,
    muted = Mist,
)

val LightPalette = CalcPalette(
    digit = KeyColors(PaperKey, InkText, PaperEdge),
    function = KeyColors(PaperPanel, Color(0xFF44506B), Color(0xFFD6CCB8)),
    operator = KeyColors(CoralKeyLight, CoralDeep, CoralEdgeLight),
    equals = KeyColors(SignalLight, InkText, SignalEdgeLight),
    accent = Rust,
    accentContainer = PaperPanel,
    cursor = CursorLight,
    tick = Color(0xFFCBC1AC),
    danger = CursorLight,
    muted = Slate,
)

val LocalCalcPalette = staticCompositionLocalOf { DarkPalette }
