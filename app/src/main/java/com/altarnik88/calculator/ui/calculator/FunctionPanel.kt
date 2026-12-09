package com.altarnik88.calculator.ui.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.ui.theme.Motion
import com.altarnik88.calculator.ui.theme.motionMillis

enum class FunctionPanelAnchor { Start, End }

internal val FunctionDeckHeight = 108.dp

/**
 * Function deck: two compact rows that unfold between the toolbar and the keypad.
 * It pushes the display up instead of covering the digits, so both stay usable.
 */
@Composable
fun FunctionDeck(
    open: Boolean,
    onClose: () -> Unit,
    onInsert: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onCloseState = rememberUpdatedState(onClose)
    BackHandler(enabled = open) { onCloseState.value() }
    val d = motionMillis(Motion.overlay)
    AnimatedVisibility(
        visible = open,
        enter = expandVertically(tween(d, easing = Motion.emphasizedDecelerate)) + fadeIn(tween(d)),
        exit = shrinkVertically(tween(d, easing = Motion.standardOut)) + fadeOut(tween(d / 2)),
        modifier = modifier,
    ) {
        KeyGrid(
            rows = FunctionKeys,
            gap = 6.dp,
            onInsert = onInsert,
            onEquals = {},
            corner = 14.dp,
            fontSize = 18.sp,
            modifier = Modifier
                .fillMaxWidth()
                .height(FunctionDeckHeight)
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
        )
    }
}
