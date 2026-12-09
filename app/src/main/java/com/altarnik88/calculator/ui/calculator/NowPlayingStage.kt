package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.engine.AngleUnit

@Composable
fun NowPlayingStage(
    angle: AngleUnit,
    result: String,
    expression: String,
    caret: Int,
    error: String?,
    resultFieldEnabled: Boolean,
    tablet: Boolean,
    showFunctions: Boolean,
    showHistory: Boolean,
    showSettings: Boolean,
    onCycleAngle: () -> Unit,
    onCaretChange: (Int) -> Unit,
    onFunctions: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
    hideSoftwareKeyboard: Boolean = true,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        if (resultFieldEnabled) {
            DisplayWell(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 8.dp),
            ) {
                Row(
                    Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AngleModeChip(
                        angle = angle,
                        onClick = onCycleAngle,
                        expression = expression,
                    )
                    ResultField(
                        text = idleResultTitle(result, expression),
                        tablet = tablet,
                        placeholder = result.isEmpty(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Spacer(Modifier.weight(1f))
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AngleModeChip(
                    angle = angle,
                    onClick = onCycleAngle,
                    expression = expression,
                )
            }
        }
        DisplayWell(modifier = Modifier.padding(bottom = 4.dp)) {
            ExpressionField(
                expression = expression,
                caret = caret,
                onCaretChange = onCaretChange,
                onPaste = onPaste,
                hideSoftwareKeyboard = hideSoftwareKeyboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            )
        }
        if (!error.isNullOrBlank()) {
            DisplayErrorLine(message = error)
        }
        DisplayToolbar(
            showFunctions = showFunctions,
            showHistory = showHistory,
            showSettings = showSettings,
            onFunctions = onFunctions,
            onHistory = onHistory,
            onSettings = onSettings,
            onClear = onClear,
            onBackspace = onBackspace,
            onPaste = onPaste,
        )
    }
}

@Composable
private fun DisplayWell(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        content = content,
    )
}
