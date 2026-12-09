package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R
import kotlin.math.roundToInt

@Composable
fun ExpressionField(
    expression: String,
    caret: Int,
    onCaretChange: (Int) -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
    hideSoftwareKeyboard: Boolean = true,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val primary = MaterialTheme.colorScheme.primary
    val style = MaterialTheme.typography.headlineSmall.copy(
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.End,
        fontSize = 22.sp,
    )
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var focused by rememberSaveable { mutableStateOf(false) }
    val safeCaret = caret.coerceIn(0, expression.length)
    val value = TextFieldValue(text = expression, selection = TextRange(safeCaret))
    val scroll = rememberScrollState()
    val density = LocalDensity.current
    val hit = 48.dp
    val hint = stringResource(R.string.idle_expression_hint)
    val showCaret = expressionCaretVisible(expression, focused)
    val onPasteState = rememberUpdatedState(onPaste)
    val onCaretChangeState = rememberUpdatedState(onCaretChange)
    val expressionState = rememberUpdatedState(expression)
    val layoutState = rememberUpdatedState(layout)
    val caretState = rememberUpdatedState(safeCaret)
    val hideKeyboardState = rememberUpdatedState(hideSoftwareKeyboard)

    LaunchedEffect(hideSoftwareKeyboard, expression, caret) {
        if (hideSoftwareKeyboard) keyboard?.hide()
    }
    LaunchedEffect(expression) {
        if (expression.isEmpty()) layout = null
    }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onPasteState.value() },
                    onTap = { focused = true },
                )
            },
    ) {
        if (expression.isEmpty()) {
            Text(
                text = hint,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textAlign = TextAlign.End,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.CenterEnd)
                    .padding(end = if (showCaret) 8.dp else 0.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                softWrap = true,
            )
            if (showCaret) {
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .width(2.dp)
                        .height(22.dp)
                        .background(primary),
                )
            }
        } else {
            val minW = maxWidth
            val cursorRect = cursorRectOrNull(layout, expression, safeCaret)
            val alignShiftPx = with(density) { maxWidth.toPx() } -
                (layout?.size?.width?.toFloat() ?: with(density) { maxWidth.toPx() })
            val caretX = (cursorRect?.left ?: 0f) + alignShiftPx.coerceAtLeast(0f)
            Box(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scroll, reverseScrolling = true),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { next ->
                        if (hideKeyboardState.value) keyboard?.hide()
                        focused = true
                        val pos = next.selection.end.coerceIn(0, expression.length)
                        if (pos != safeCaret) onCaretChange(pos)
                    },
                    readOnly = true,
                    textStyle = style,
                    cursorBrush = SolidColor(Color.Transparent),
                    singleLine = true,
                    onTextLayout = { layout = it },
                    decorationBox = { inner ->
                        Box(
                            Modifier
                                .widthIn(min = minW)
                                .heightIn(min = 48.dp),
                            contentAlignment = Alignment.CenterEnd,
                        ) {
                            inner()
                        }
                    },
                    modifier = Modifier.widthIn(min = minW),
                )
                if (showCaret && cursorRect != null) {
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    (caretX - with(density) { hit.toPx() } / 2f).roundToInt(),
                                    (cursorRect.center.y - with(density) { hit.toPx() } / 2f).roundToInt(),
                                )
                            }
                            .size(hit)
                            .pointerInput(Unit) {
                                var originX = 0f
                                detectDragGestures(
                                    onDragStart = {
                                        val rect = cursorRectOrNull(
                                            layoutState.value,
                                            expressionState.value,
                                            caretState.value,
                                        ) ?: return@detectDragGestures
                                        originX = rect.left
                                    },
                                ) { change, dragAmount ->
                                    change.consume()
                                    val lay = layoutState.value ?: return@detectDragGestures
                                    val expr = expressionState.value
                                    val text = lay.layoutInput.text.text
                                    if (text != expr) return@detectDragGestures
                                    originX += dragAmount.x
                                    val caretForY = caretState.value.coerceIn(0, text.length)
                                    if (caretForY !in 0..text.length) return@detectDragGestures
                                    val yRect = lay.getCursorRect(caretForY)
                                    val pos = lay.getOffsetForPosition(
                                        Offset(originX, yRect.top + yRect.height / 2f),
                                    )
                                    onCaretChangeState.value(pos.coerceIn(0, expr.length))
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .height(22.dp)
                                .background(primary),
                        )
                    }
                }
            }
        }
    }
}

internal fun cursorRectOrNull(
    layout: TextLayoutResult?,
    expression: String,
    caret: Int,
): Rect? {
    val lay = layout ?: return null
    val text = lay.layoutInput.text.text
    if (text != expression) return null
    if (caret !in 0..text.length) return null
    return lay.getCursorRect(caret)
}
