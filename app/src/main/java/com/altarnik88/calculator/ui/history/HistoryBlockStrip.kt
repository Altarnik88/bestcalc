package com.altarnik88.calculator.ui.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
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
        // Soft fade at the bottom edge so a row cut by the strip height reads as "more below".
        modifier = modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0.78f to Color.Black,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            },
        showToolbar = false,
        fillHeight = false,
    )
}
