package com.altarnik88.calculator.ui.calculator

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.ui.theme.KeyColors
import com.altarnik88.calculator.ui.theme.LocalCalcPalette
import com.altarnik88.calculator.ui.theme.Motion

enum class KeyKind { Digit, Function, Operator, Equals }

internal fun keyKindOf(label: String): KeyKind = when (label) {
    "=" -> KeyKind.Equals
    "+", "−", "×", "÷" -> KeyKind.Operator
    in DIGITS -> KeyKind.Digit
    else -> KeyKind.Function
}

private val DIGITS = setOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", ".")

@Composable
internal fun colorsFor(kind: KeyKind): KeyColors {
    val p = LocalCalcPalette.current
    return when (kind) {
        KeyKind.Digit -> p.digit
        KeyKind.Function -> p.function
        KeyKind.Operator -> p.operator
        KeyKind.Equals -> p.equals
    }
}

/**
 * Rounded-slab key. The darker lip under the slab sinks on press and the slab dips
 * with a soft spring, so a tap reads as a physical press without a heavy ripple.
 */
@Composable
fun CalcKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: KeyKind = keyKindOf(label),
    contentDescription: String? = null,
    corner: Dp = 20.dp,
    fontSize: TextUnit = defaultKeyFontSize(label, kind),
    minHeight: Dp = 48.dp,
) {
    val colors = colorsFor(kind)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, Motion.press, label = "press")
    val shape = RoundedCornerShape(corner)
    val desc = contentDescription ?: spokenLabel(label)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .graphicsLayer {
                val s = 1f - 0.05f * press
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val r = corner.toPx()
                val lip = 3.dp.toPx() * (1f - press)
                drawRoundRect(colors.edge, cornerRadius = CornerRadius(r, r))
                drawRoundRect(
                    colors.container,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height - lip),
                    cornerRadius = CornerRadius(r, r),
                )
            }
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = ripple(bounded = true, color = colors.content),
                role = Role.Button,
                onClick = onClick,
            )
            .clearAndSetSemantics {
                this.contentDescription = desc
                this.role = Role.Button
                onClick { onClick(); true }
            }
            .padding(bottom = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = colors.content,
            fontSize = fontSize,
            fontWeight = if (kind == KeyKind.Digit) FontWeight.Medium else FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

internal fun defaultKeyFontSize(label: String, kind: KeyKind): TextUnit = when {
    label.length >= 3 -> 17.sp
    label.length == 2 -> 20.sp
    kind == KeyKind.Equals -> 34.sp
    kind == KeyKind.Operator -> 32.sp
    else -> 28.sp
}

internal fun spokenLabel(label: String): String = when (label) {
    "−" -> "минус"
    "+" -> "плюс"
    "×" -> "умножить"
    "÷" -> "разделить"
    "^" -> "степень"
    "%" -> "процент"
    "√" -> "корень"
    "." -> "точка"
    "!" -> "факториал"
    else -> label
}
