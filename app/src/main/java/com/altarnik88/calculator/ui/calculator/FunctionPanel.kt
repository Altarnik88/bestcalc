package com.altarnik88.calculator.ui.calculator

import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.ui.theme.Motion
import com.altarnik88.calculator.ui.theme.motionMillis
import kotlin.math.min
import kotlinx.coroutines.CancellationException

enum class FunctionPanelAnchor { Start, End }

@Composable
fun FunctionPanel(
    open: Boolean,
    anchor: FunctionPanelAnchor,
    onClose: () -> Unit,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val duration = motionMillis(Motion.overlay)
    val progress = remember { Animatable(if (open) 1f else 0f) }
    var backProgress by remember { mutableFloatStateOf(0f) }
    val onCloseState = rememberUpdatedState(onClose)

    LaunchedEffect(open, duration) {
        backProgress = 0f
        val target = if (open) 1f else 0f
        if (duration == 0) {
            progress.snapTo(target)
        } else {
            val easing = if (open) Motion.emphasizedDecelerate else Motion.standardOut
            progress.animateTo(target, tween(duration, easing = easing))
        }
    }

    BackHandler(enabled = open) { onCloseState.value() }
    PredictiveBackHandler(enabled = open) { events ->
        try {
            events.collect { event ->
                backProgress = event.progress
            }
            onCloseState.value()
        } catch (e: CancellationException) {
            backProgress = 0f
            throw e
        }
    }

    val revealed = (progress.value * (1f - backProgress)).coerceIn(0f, 1f)
    if (revealed <= 0f && !open) return

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val panelWidth = maxWidth * 0.6f
        val widthPx = with(LocalDensity.current) { panelWidth.toPx() }
        val fromStart = anchor == FunctionPanelAnchor.Start
        val fromStartState = rememberUpdatedState(fromStart)
        val widthPxState = rememberUpdatedState(widthPx)
        val translation = if (fromStart) {
            -(1f - revealed) * widthPx
        } else {
            (1f - revealed) * widthPx
        }
        FunctionPanelScrim(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = { onCloseState.value() }),
        )
        Box(
            modifier = Modifier
                .align(if (fromStart) Alignment.CenterStart else Alignment.CenterEnd)
                .width(panelWidth)
                .fillMaxHeight()
                .graphicsLayer { translationX = translation }
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .windowInsetsPadding(
                    WindowInsets.systemGestures
                        .union(WindowInsets.navigationBars)
                        .union(WindowInsets.statusBars),
                )
                .pointerInput(Unit) {
                    var dragged = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val start = fromStartState.value
                            val width = widthPxState.value
                            if (start && dragged < -width * 0.25f) onCloseState.value()
                            if (!start && dragged > width * 0.25f) onCloseState.value()
                            dragged = 0f
                        },
                    ) { _, amount ->
                        dragged += amount
                    }
                },
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.functions_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                FunctionKeyGrid(
                    onInsert = onInsert,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun FunctionPanelScrim(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color.Black.copy(alpha = 0.4f)),
    )
}

@Composable
fun FunctionKeyGrid(
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val cell = min((maxWidth / 3).value, (maxHeight / 4).value).dp
        val keySize = resolvedKeySize(cell)
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
        ) {
            FunctionKeys.forEach { row ->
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
