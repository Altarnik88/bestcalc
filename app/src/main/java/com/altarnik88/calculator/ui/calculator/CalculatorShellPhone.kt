package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.engine.AngleUnit
import com.altarnik88.calculator.ui.history.HistoryBlockStrip

@Composable
fun CalculatorShellPhone(
    expression: String,
    caret: Int,
    angle: AngleUnit,
    result: String,
    error: String?,
    settings: Settings,
    history: List<HistoryEntry>,
    panel: FunctionPanelAnchor?,
    onKey: (String) -> Unit,
    onCaretChange: (Int) -> Unit,
    onCycleAngle: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onOpenPanel: (FunctionPanelAnchor) -> Unit,
    onFunctions: () -> Unit,
    onClosePanel: () -> Unit,
    onOpenHistory: () -> Unit,
    onHistoryItem: (HistoryEntry) -> Unit,
    onHistoryInsertResult: (HistoryEntry) -> Unit,
    onHistoryComment: (HistoryEntry) -> Unit,
    onHistoryCopy: (HistoryEntry) -> Unit,
    onHistoryDelete: (HistoryEntry) -> Unit,
    onSettings: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
    hideSoftwareKeyboard: Boolean = true,
) {
    val playInsets = WindowInsets.navigationBars.union(WindowInsets.systemGestures)
    val onKeyState = rememberUpdatedState(onKey)
    val onEquals = remember { { onKeyState.value("=") } }
    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        var lastPanel by remember { mutableStateOf(FunctionPanelAnchor.End) }
        SideEffect {
            if (panel != null) lastPanel = panel
        }
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.union(playInsets)),
        ) {
            val stripMax = maxHeight * 0.4f
            val compactHeight = maxHeight < 520.dp
            Column(Modifier.fillMaxSize()) {
                if (settings.historyBlockEnabled && history.isNotEmpty()) {
                    HistoryBlockStrip(
                        entries = history,
                        onItemClick = onHistoryItem,
                        onInsertResult = onHistoryInsertResult,
                        onComment = onHistoryComment,
                        onCopy = onHistoryCopy,
                        onDelete = onHistoryDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = stripMax),
                    )
                }
                NowPlayingStage(
                    angle = angle,
                    result = result,
                    expression = expression,
                    caret = caret,
                    error = error,
                    resultFieldEnabled = settings.resultFieldEnabled,
                    tablet = false,
                    showFunctions = true,
                    showHistory = true,
                    showSettings = true,
                    onCycleAngle = onCycleAngle,
                    onCaretChange = onCaretChange,
                    onFunctions = onFunctions,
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
                    tablet = false,
                    onInsert = onKey,
                    onEquals = onEquals,
                    onEdgeSwipe = onOpenPanel,
                    modifier = if (compactHeight) {
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .weight(1f, fill = false)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                )
            }
        }
        FunctionPanel(
            open = panel != null,
            anchor = panel ?: lastPanel,
            onClose = onClosePanel,
            onInsert = onKey,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
