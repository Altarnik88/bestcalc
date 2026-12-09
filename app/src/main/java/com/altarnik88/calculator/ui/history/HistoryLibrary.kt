package com.altarnik88.calculator.ui.history

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.HistoryEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryLibrary(
    entries: List<HistoryEntry>,
    compact: Boolean,
    onItemClick: (HistoryEntry) -> Unit,
    onInsertResult: (HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    onComment: (HistoryEntry) -> Unit,
    onCopy: (HistoryEntry) -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    modifier: Modifier = Modifier,
    showToolbar: Boolean = !compact,
    showSettings: Boolean = false,
    onSettings: () -> Unit = {},
    fillHeight: Boolean = true,
) {
    val todayLabel = stringResource(R.string.history_today)
    val yesterdayLabel = stringResource(R.string.history_yesterday)
    val groups = remember(entries, todayLabel, yesterdayLabel) {
        groupHistory(entries, todayLabel = todayLabel, yesterdayLabel = yesterdayLabel)
    }
    Column(
        modifier
            .then(
                if (fillHeight) Modifier.fillMaxSize()
                else Modifier.fillMaxWidth().wrapContentHeight(),
            )
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (showToolbar) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
                Spacer(Modifier.weight(1f))
                if (showSettings) {
                    IconButton(onClick = onSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                var menu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menu = true }) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.cd_more),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.history_clear)) },
                            onClick = {
                                menu = false
                                onClearHistory()
                            },
                        )
                    }
                }
            }
        }
        if (entries.isEmpty()) {
            if (!compact) {
                EmptyHistory(Modifier.fillMaxWidth().padding(vertical = 40.dp))
            }
        } else {
            LazyColumn(
                modifier = if (fillHeight) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier.fillMaxWidth().wrapContentHeight()
                },
            ) {
                groups.forEach { (label, items) ->
                    stickyHeader(key = "h-$label") {
                        Text(
                            text = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 20.dp, vertical = if (compact) 4.dp else 8.dp),
                            color = com.altarnik88.calculator.ui.theme.LocalCalcPalette.current.accent,
                            style = MaterialTheme.typography.labelMedium,
                            letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        )
                    }
                    items(items, key = { it.id }) { entry ->
                        HistoryRecordRow(
                            entry = entry,
                            onClick = { onItemClick(entry) },
                            onInsertResult = { onInsertResult(entry) },
                            onComment = { onComment(entry) },
                            onCopy = { onCopy(entry) },
                            onDelete = { onDelete(entry) },
                            compact = compact,
                        )
                    }
                }
            }
        }
    }
}

internal fun groupHistory(
    entries: List<HistoryEntry>,
    now: Long = System.currentTimeMillis(),
    todayLabel: String,
    yesterdayLabel: String,
): List<Pair<String, List<HistoryEntry>>> {
    val newestFirst = entries.sortedWith(
        compareByDescending<HistoryEntry> { it.createdAt }.thenByDescending { it.id },
    )
    val grouped = linkedMapOf<String, MutableList<HistoryEntry>>()
    for (entry in newestFirst) {
        val label = historyDateLabel(entry.createdAt, now, todayLabel, yesterdayLabel)
        grouped.getOrPut(label) { mutableListOf() }.add(entry)
    }
    return grouped.map { it.key to it.value }
}

internal fun historyDateLabel(
    createdAt: Long,
    now: Long,
    todayLabel: String,
    yesterdayLabel: String,
): String {
    val locale = Locale("ru")
    val then = Calendar.getInstance().apply { timeInMillis = createdAt }
    val today = Calendar.getInstance().apply { timeInMillis = now }
    fun start(c: Calendar): Calendar = Calendar.getInstance().apply {
        timeInMillis = c.timeInMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val days = ((start(today).timeInMillis - start(then).timeInMillis) / 86_400_000L).toInt()
    return when {
        days == 0 -> todayLabel
        days == 1 -> yesterdayLabel
        then.get(Calendar.YEAR) == today.get(Calendar.YEAR) ->
            SimpleDateFormat("d MMMM", locale).format(then.time)
        else -> SimpleDateFormat("d MMMM yyyy", locale).format(then.time)
    }
}
