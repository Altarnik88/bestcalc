package com.altarnik88.calculator.ui.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.ui.theme.LocalCalcPalette
import com.altarnik88.calculator.ui.theme.PlexMono

/**
 * One calculation on the tape. Tap puts the expression back, long press opens actions.
 * No per-row "more" button: the dots cluttered the strip.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryRecordRow(
    entry: HistoryEntry,
    onClick: () -> Unit,
    onInsertResult: () -> Unit,
    onComment: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val palette = LocalCalcPalette.current
    var menu by remember { mutableStateOf(false) }
    val aInsertExpr = stringResource(R.string.history_insert_expression)
    val aInsertRes = stringResource(R.string.history_insert_result)
    val aComment = stringResource(R.string.history_comment)
    val aCopy = stringResource(R.string.history_copy)
    val aDelete = stringResource(R.string.history_delete)
    Box(modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menu = true },
                    onLongClickLabel = stringResource(R.string.cd_more),
                )
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(aInsertRes) { onInsertResult(); true },
                        CustomAccessibilityAction(aComment) { onComment(); true },
                        CustomAccessibilityAction(aCopy) { onCopy(); true },
                        CustomAccessibilityAction(aDelete) { onDelete(); true },
                    )
                }
                .padding(horizontal = 20.dp, vertical = if (compact) 5.dp else 8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = entry.expression,
                color = palette.muted,
                fontFamily = PlexMono,
                fontSize = if (compact) 14.sp else 15.sp,
                maxLines = if (compact) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "= ${entry.result}",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = if (compact) 18.sp else 20.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            if (entry.comment.isNotBlank()) {
                Text(
                    text = entry.comment,
                    color = palette.accent,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(end = 20.dp)) {
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
        ) {
            DropdownMenuItem(text = { Text(aInsertExpr) }, onClick = { menu = false; onClick() })
            DropdownMenuItem(text = { Text(aInsertRes) }, onClick = { menu = false; onInsertResult() })
            DropdownMenuItem(text = { Text(aComment) }, onClick = { menu = false; onComment() })
            DropdownMenuItem(text = { Text(aCopy) }, onClick = { menu = false; onCopy() })
            DropdownMenuItem(
                text = { Text(aDelete, color = palette.danger) },
                onClick = { menu = false; onDelete() },
            )
        }
        }
    }
}
