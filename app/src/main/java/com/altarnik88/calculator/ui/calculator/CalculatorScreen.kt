package com.altarnik88.calculator.ui.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.ui.history.CommentEditorDialog
import com.altarnik88.calculator.ui.history.ConfirmClearHistoryDialog
import com.altarnik88.calculator.ui.history.ConfirmDeleteRecordDialog
import com.altarnik88.calculator.ui.history.HistoryLibrarySheet

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onOpenSettings: () -> Unit,
) {
    val expression by viewModel.expression.collectAsStateWithLifecycle()
    val caret by viewModel.caret.collectAsStateWithLifecycle()
    val angle by viewModel.angle.collectAsStateWithLifecycle()
    val result by viewModel.result.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val undoClearAvailable by viewModel.undoClearAvailable.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var lastAnchor by rememberSaveable { mutableStateOf(FunctionPanelAnchor.End) }
    var panel by rememberSaveable { mutableStateOf<FunctionPanelAnchor?>(null) }
    var historySheet by remember { mutableStateOf(false) }
    var commentFor by remember { mutableStateOf<HistoryEntry?>(null) }
    var deleteFor by remember { mutableStateOf<HistoryEntry?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val settingsState = rememberUpdatedState(settings)
    val onOpenSettingsState = rememberUpdatedState(onOpenSettings)
    val lastAnchorState = rememberUpdatedState(lastAnchor)

    val onKey = remember(viewModel, context) {
        { token: String ->
            vibrateKey(context, settingsState.value.vibrationMs)
            if (token == "=") viewModel.evaluateEquals() else viewModel.insert(token)
        }
    }
    val onInsert = remember(viewModel, context) {
        { token: String ->
            vibrateKey(context, settingsState.value.vibrationMs)
            viewModel.insert(token)
        }
    }
    val onEquals = remember(viewModel, context) {
        {
            vibrateKey(context, settingsState.value.vibrationMs)
            viewModel.evaluateEquals()
        }
    }
    val onBackspace = remember(viewModel, context) {
        {
            vibrateKey(context, settingsState.value.vibrationMs)
            viewModel.backspace()
        }
    }
    val onPaste = remember(viewModel, context) {
        { viewModel.paste(readClipboard(context)) }
    }
    val onOpenPanel = remember {
        { anchor: FunctionPanelAnchor ->
            lastAnchor = anchor
            panel = anchor
        }
    }
    val onFunctions = remember {
        {
            panel = lastAnchorState.value
        }
    }
    val onClosePanel = remember { { panel = null } }
    val onOpenHistory = remember { { historySheet = true } }
    val onDismissHistory = remember { { historySheet = false } }
    val onHistoryItem = remember(viewModel) {
        { entry: HistoryEntry ->
            viewModel.insertExpression(entry.expression)
            historySheet = false
        }
    }
    val onHistoryInsertResult = remember(viewModel) {
        { entry: HistoryEntry ->
            viewModel.insertResult(entry.result)
            historySheet = false
        }
    }
    val onHistoryComment = remember { { entry: HistoryEntry -> commentFor = entry } }
    val onHistoryCopy = remember(context) { { entry: HistoryEntry -> copyHistory(context, entry) } }
    val onHistoryDelete = remember { { entry: HistoryEntry -> deleteFor = entry } }
    val onClearHistory = remember { { confirmClear = true } }
    val onSettings = remember { { onOpenSettingsState.value() } }
    val onHistorySettings = remember {
        {
            historySheet = false
            onOpenSettingsState.value()
        }
    }
    val onCaretChange = remember(viewModel) { { pos: Int -> viewModel.setCaret(pos) } }
    val onCycleAngle = remember(viewModel) { { viewModel.cycleAngle() } }
    val onClear = remember(viewModel) { { viewModel.clear() } }

    LaunchedEffect(undoClearAvailable) {
        if (!undoClearAvailable) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = context.getString(R.string.undo_clear_message),
            actionLabel = context.getString(R.string.undo_clear_action),
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoClear()
        }
    }

    Box(Modifier.fillMaxSize()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val tablet = maxWidth >= 600.dp && maxHeight >= 480.dp
            if (tablet) {
                CalculatorShellTablet(
                    expression = expression,
                    caret = caret,
                    angle = angle,
                    result = result,
                    error = error,
                    settings = settings,
                    history = history,
                    onInsert = onInsert,
                    onEquals = onEquals,
                    onCaretChange = onCaretChange,
                    onCycleAngle = onCycleAngle,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onSettings = onSettings,
                    onPaste = onPaste,
                    onHistoryItem = onHistoryItem,
                    onHistoryInsertResult = onHistoryInsertResult,
                    onHistoryComment = onHistoryComment,
                    onHistoryCopy = onHistoryCopy,
                    onHistoryDelete = onHistoryDelete,
                    onClearHistory = onClearHistory,
                    onOpenHistory = onOpenHistory,
                    hideSoftwareKeyboard = commentFor == null,
                )
            } else {
                CalculatorShellPhone(
                    expression = expression,
                    caret = caret,
                    angle = angle,
                    result = result,
                    error = error,
                    settings = settings,
                    history = history,
                    panel = panel,
                    onKey = onKey,
                    onCaretChange = onCaretChange,
                    onCycleAngle = onCycleAngle,
                    onClear = onClear,
                    onBackspace = onBackspace,
                    onOpenPanel = onOpenPanel,
                    onFunctions = onFunctions,
                    onClosePanel = onClosePanel,
                    onOpenHistory = onOpenHistory,
                    onHistoryItem = onHistoryItem,
                    onHistoryInsertResult = onHistoryInsertResult,
                    onHistoryComment = onHistoryComment,
                    onHistoryCopy = onHistoryCopy,
                    onHistoryDelete = onHistoryDelete,
                    onSettings = onSettings,
                    onPaste = onPaste,
                    hideSoftwareKeyboard = commentFor == null,
                )
            }
            if (historySheet) {
                HistoryLibrarySheet(
                    entries = history,
                    onItemClick = onHistoryItem,
                    onInsertResult = onHistoryInsertResult,
                    onClearHistory = onClearHistory,
                    onSettings = onHistorySettings,
                    onComment = onHistoryComment,
                    onCopy = onHistoryCopy,
                    onDelete = onHistoryDelete,
                    onDismiss = onDismissHistory,
                )
            }
            val landscapePhone = !tablet && maxWidth > maxHeight
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = if (landscapePhone) {
                    // Keys fill the right half in landscape: show the snackbar over the display.
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(0.5f)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(bottom = 72.dp)
                } else {
                    Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(
                            bottom = if (tablet) TabletKeypadHeight else PhoneKeypadHeight +
                                if (panel != null) FunctionDeckHeight else 0.dp,
                        )
                },
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    actionColor = MaterialTheme.colorScheme.inversePrimary,
                    shape = RoundedCornerShape(14.dp),
                )
            }
        }
    }

    commentFor?.let { entry ->
        CommentEditorDialog(
            initial = entry.comment,
            onSave = { text ->
                viewModel.updateComment(entry.id, text)
                commentFor = null
            },
            onDismiss = { commentFor = null },
        )
    }

    deleteFor?.let { entry ->
        ConfirmDeleteRecordDialog(
            onConfirm = {
                viewModel.remove(entry.id)
                deleteFor = null
            },
            onDismiss = { deleteFor = null },
        )
    }

    if (confirmClear) {
        ConfirmClearHistoryDialog(
            onConfirm = {
                viewModel.clearHistory()
                confirmClear = false
            },
            onDismiss = { confirmClear = false },
        )
    }
}

private fun copyHistory(context: Context, entry: HistoryEntry) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("history", "${entry.expression} = ${entry.result}"))
    if (Build.VERSION.SDK_INT < 33) {
        Toast.makeText(context, context.getString(R.string.copied), Toast.LENGTH_SHORT).show()
    }
}

private fun readClipboard(context: Context): String {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = clipboard.primaryClip ?: return ""
    if (clip.itemCount == 0) return ""
    return clip.getItemAt(0).coerceToText(context).toString()
}
