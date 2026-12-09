package com.altarnik88.calculator.ui.history

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.data.HistoryEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryLibrarySheet(
    entries: List<HistoryEntry>,
    onItemClick: (HistoryEntry) -> Unit,
    onInsertResult: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onSettings: () -> Unit,
    onComment: (HistoryEntry) -> Unit,
    onCopy: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = MaterialTheme.colorScheme.surface,
        scrimColor = Color.Black.copy(alpha = 0.4f),
        modifier = Modifier.navigationBarsPadding(),
    ) {
        HistoryLibrary(
            entries = entries,
            compact = false,
            onItemClick = onItemClick,
            onInsertResult = onInsertResult,
            onClearHistory = onClearHistory,
            onComment = onComment,
            onCopy = onCopy,
            onDelete = onDelete,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 360.dp),
            showToolbar = true,
            showSettings = true,
            onSettings = onSettings,
        )
    }
}

@Composable
fun HistoryLibraryRail(
    entries: List<HistoryEntry>,
    onItemClick: (HistoryEntry) -> Unit,
    onInsertResult: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onComment: (HistoryEntry) -> Unit,
    onCopy: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    HistoryLibrary(
        entries = entries,
        compact = false,
        onItemClick = onItemClick,
        onInsertResult = onInsertResult,
        onClearHistory = onClearHistory,
        onComment = onComment,
        onCopy = onCopy,
        onDelete = onDelete,
        modifier = modifier,
        showToolbar = true,
        showSettings = false,
    )
}
