package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.engine.AngleUnit
import com.altarnik88.calculator.ui.history.HistoryLibraryRail

@Composable
fun CalculatorShellTablet(
    expression: String,
    caret: Int,
    angle: AngleUnit,
    result: String,
    error: String?,
    settings: Settings,
    history: List<HistoryEntry>,
    onInsert: (String) -> Unit,
    onEquals: () -> Unit,
    onCaretChange: (Int) -> Unit,
    onCycleAngle: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onSettings: () -> Unit,
    onPaste: () -> Unit,
    onHistoryItem: (HistoryEntry) -> Unit,
    onHistoryInsertResult: (HistoryEntry) -> Unit,
    onHistoryComment: (HistoryEntry) -> Unit,
    onHistoryCopy: (HistoryEntry) -> Unit,
    onHistoryDelete: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onOpenHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
    hideSoftwareKeyboard: Boolean = true,
) {
    val playInsets = WindowInsets.navigationBars.union(WindowInsets.systemGestures)
    Row(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.union(playInsets)),
    ) {
        if (settings.historyBlockEnabled) {
            HistoryLibraryRail(
                entries = history,
                onItemClick = onHistoryItem,
                onInsertResult = onHistoryInsertResult,
                onClearHistory = onClearHistory,
                onComment = onHistoryComment,
                onCopy = onHistoryCopy,
                onDelete = onHistoryDelete,
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxHeight(),
            )
            VerticalDivider(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight(),
                color = MaterialTheme.colorScheme.outline,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            NowPlayingStage(
                angle = angle,
                result = result,
                expression = expression,
                caret = caret,
                error = error,
                resultFieldEnabled = settings.resultFieldEnabled,
                tablet = true,
                showFunctions = false,
                showHistory = !settings.historyBlockEnabled,
                showSettings = true,
                onCycleAngle = onCycleAngle,
                onCaretChange = onCaretChange,
                onFunctions = {},
                onHistory = onOpenHistory,
                onSettings = onSettings,
                onClear = onClear,
                onBackspace = onBackspace,
                onPaste = onPaste,
                hideSoftwareKeyboard = hideSoftwareKeyboard,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )
            PlayerKeypad(
                tablet = true,
                onInsert = onInsert,
                onEquals = onEquals,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
