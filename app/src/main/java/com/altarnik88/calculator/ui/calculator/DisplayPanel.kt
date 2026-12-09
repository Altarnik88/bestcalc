package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.engine.AngleUnit

/** Open display: live result, the expression on its scale, then the edit toolbar. No boxed wells. */
@Composable
fun DisplayPanel(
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
    functionsOpen: Boolean = false,
) {
    Column(
        modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.weight(1f))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AngleModeChip(angle = angle, onClick = onCycleAngle, expression = expression)
            if (resultFieldEnabled) {
                ResultField(
                    text = idleResultTitle(result, expression),
                    tablet = tablet,
                    placeholder = result.isEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                )
            } else {
                Spacer(Modifier.weight(1f))
            }
        }
        ExpressionField(
            expression = expression,
            caret = caret,
            onCaretChange = onCaretChange,
            onPaste = onPaste,
            hideSoftwareKeyboard = hideSoftwareKeyboard,
            modifier = Modifier.fillMaxWidth(),
        )
        if (!error.isNullOrBlank()) {
            DisplayErrorLine(message = error)
        }
        DisplayToolbar(
            showFunctions = showFunctions,
            showHistory = showHistory,
            showSettings = showSettings,
            functionsOpen = functionsOpen,
            onFunctions = onFunctions,
            onHistory = onHistory,
            onSettings = onSettings,
            onClear = onClear,
            onBackspace = onBackspace,
            onPaste = onPaste,
        )
    }
}
