package com.altarnik88.calculator.ui.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.altarnik88.calculator.data.HistoryEntry

@Composable
fun HistoryBlockStrip(
    entries: List<HistoryEntry>,
    onItemClick: (HistoryEntry) -> Unit,
    onInsertResult: (HistoryEntry) -> Unit,
    onComment: (HistoryEntry) -> Unit,
    onCopy: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    HistoryLibrary(
        entries = entries,
        compact = true,
        onItemClick = onItemClick,
        onInsertResult = onInsertResult,
        onClearHistory = {},
        onComment = onComment,
        onCopy = onCopy,
        onDelete = onDelete,
        modifier = modifier,
        showToolbar = false,
        fillHeight = false,
    )
}
