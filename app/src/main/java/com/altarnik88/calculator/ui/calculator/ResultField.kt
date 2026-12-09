package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun ResultField(
    text: String,
    tablet: Boolean,
    modifier: Modifier = Modifier,
    placeholder: Boolean = false,
) {
    val min = if (tablet) 56.sp else 28.sp
    val max = if (tablet) 112.sp else 44.sp
    val color = if (placeholder) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onBackground
    }
    AutoSizeText(
        text = text,
        min = min,
        max = max,
        style = MaterialTheme.typography.displayMedium.copy(
            color = color,
            textAlign = TextAlign.End,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
internal fun AutoSizeText(
    text: String,
    min: TextUnit,
    max: TextUnit,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterEnd) {
        val measurer = rememberTextMeasurer()
        val maxPx = with(LocalDensity.current) { maxWidth.toPx() }
        val lastFit = remember(text, min, max, maxPx, style, measurer) {
            fitFontSize(measurer, text, style, min.value, max.value, maxPx)
        }
        Text(
            text = text,
            style = style.copy(fontSize = lastFit.sp),
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun fitFontSize(
    measurer: TextMeasurer,
    text: String,
    style: TextStyle,
    minSp: Float,
    maxSp: Float,
    maxPx: Float,
): Float {
    var lo = minSp
    var hi = maxSp
    var best = lo
    repeat(12) {
        val mid = (lo + hi) / 2f
        val result = measurer.measure(
            text = text,
            style = style.copy(fontSize = mid.sp),
            maxLines = 1,
            softWrap = false,
            constraints = Constraints(maxWidth = Constraints.Infinity),
        )
        if (result.size.width <= maxPx) {
            best = mid
            lo = mid
        } else {
            hi = mid
        }
    }
    return best
}
