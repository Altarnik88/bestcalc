package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
    val onKeyState = rememberUpdatedState(onKey)
    val onEquals = remember { { onKeyState.value("=") } }
    val functionsOpen = panel != null
    // Only safeDrawing: system-gesture insets are touch zones, not drawing margins.
    // Padding by them painted empty side bands around the calculator (light-theme bug).
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val landscape = maxWidth > maxHeight
        val stripMax = maxHeight * when {
            landscape -> 0.34f
            functionsOpen -> 0.22f
            else -> 0.3f
        }
        val compactHeight = !landscape && maxHeight < 560.dp
        val strip: @Composable () -> Unit = {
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
        }
        val display: @Composable (Modifier) -> Unit = { m ->
            DisplayPanel(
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
                functionsOpen = functionsOpen,
                onCycleAngle = onCycleAngle,
                onCaretChange = onCaretChange,
                onFunctions = { if (functionsOpen) onClosePanel() else onFunctions() },
                onHistory = onOpenHistory,
                onSettings = onSettings,
                onClear = onClear,
                onBackspace = onBackspace,
                onPaste = onPaste,
                hideSoftwareKeyboard = hideSoftwareKeyboard,
                modifier = m,
            )
        }
        val deck: @Composable () -> Unit = {
            FunctionDeck(
                open = functionsOpen,
                onClose = onClosePanel,
                onInsert = onKey,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        val onSwipe: (FunctionPanelAnchor) -> Unit = { if (functionsOpen) onClosePanel() else onOpenPanel(it) }
        if (landscape) {
            // Landscape phone: display and history on the left, keys on the right at full height.
            Row(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    strip()
                    display(Modifier.weight(1f).fillMaxWidth())
                }
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    deck()
                    Keypad(
                        tablet = false,
                        onInsert = onKey,
                        onEquals = onEquals,
                        onEdgeSwipe = onSwipe,
                        fillHeight = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                strip()
                display(Modifier.weight(1f).fillMaxWidth())
                deck()
                Keypad(
                    tablet = false,
                    onInsert = onKey,
                    onEquals = onEquals,
                    onEdgeSwipe = onSwipe,
                    modifier = if (compactHeight) {
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .weight(1f, fill = false)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                )
            }
        }
    }
}
