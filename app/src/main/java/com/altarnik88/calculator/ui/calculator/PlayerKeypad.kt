package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.min

internal val PhoneKeypadHeight = 288.dp
internal val TabletKeypadHeight = 320.dp

@Composable
fun PlayerKeypad(
    tablet: Boolean,
    onInsert: (String) -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier,
    onEdgeSwipe: ((FunctionPanelAnchor) -> Unit)? = null,
) {
    val rows = if (tablet) TabletKeys else PhoneKeys
    val height = if (tablet) TabletKeypadHeight else PhoneKeypadHeight
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .then(if (onEdgeSwipe == null) Modifier else Modifier.edgeSwipe(onEdgeSwipe))
            .padding(8.dp),
    ) {
        val cols = rows.first().size
        val cell = min(
            (maxWidth / cols).value,
            (maxHeight / rows.size).value,
        ).dp
        val keySize = resolvedKeySize(cell)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (key.isEquals) {
                                EqualsKey(
                                    onClick = onEquals,
                                    size = keySize,
                                )
                            } else {
                                RoundKey(
                                    label = key.label,
                                    onClick = { key.insert?.let(onInsert) },
                                    size = keySize,
                                )
                            }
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
