package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

internal val PhoneKeypadHeight = 312.dp
internal val TabletKeypadHeight = 340.dp
internal val KeyGap = 8.dp

@Composable
fun Keypad(
    tablet: Boolean,
    onInsert: (String) -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier,
    onEdgeSwipe: ((FunctionPanelAnchor) -> Unit)? = null,
    fillHeight: Boolean = false,
) {
    val rows = if (tablet) TabletKeys else PhoneKeys
    val height = if (tablet) TabletKeypadHeight else PhoneKeypadHeight
    KeyGrid(
        rows = rows,
        gap = KeyGap,
        onInsert = onInsert,
        onEquals = onEquals,
        modifier = modifier
            .fillMaxWidth()
            .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier.height(height))
            .then(if (onEdgeSwipe == null) Modifier else Modifier.edgeSwipe(onEdgeSwipe))
            .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
    )
}

@Composable
internal fun KeyGrid(
    rows: List<List<CalcKey>>,
    gap: Dp,
    onInsert: (String) -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    fontSize: TextUnit = TextUnit.Unspecified,
) {
    val onInsertState = rememberUpdatedState(onInsert)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(gap),
            ) {
                row.forEach { key ->
                    val cell = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                    if (key.isEquals) {
                        EqualsKey(onClick = onEquals, modifier = cell)
                    } else {
                        val click = remember(key) { { key.insert?.let { onInsertState.value(it) }; Unit } }
                        if (fontSize == TextUnit.Unspecified) {
                            CalcKeyButton(label = key.label, onClick = click, modifier = cell, corner = corner)
                        } else {
                            CalcKeyButton(label = key.label, onClick = click, modifier = cell, corner = corner, fontSize = fontSize, minHeight = 40.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.edgeSwipe(onEdgeSwipe: (FunctionPanelAnchor) -> Unit): Modifier {
    val density = LocalDensity.current
    val onEdgeSwipeState = rememberUpdatedState(onEdgeSwipe)
    return pointerInput(Unit) {
        val edgePx = with(density) { 32.dp.toPx() }
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val startX = down.position.x
            val fromStart = startX <= edgePx
            val fromEnd = startX >= size.width - edgePx
            if (!fromStart && !fromEnd) return@awaitEachGesture
            var total = 0f
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.first()
                total += change.position.x - change.previousPosition.x
                if (change.changedToUp()) break
            }
            if (fromStart && total > 48f) onEdgeSwipeState.value(FunctionPanelAnchor.Start)
            if (fromEnd && total < -48f) onEdgeSwipeState.value(FunctionPanelAnchor.End)
        }
    }
}
