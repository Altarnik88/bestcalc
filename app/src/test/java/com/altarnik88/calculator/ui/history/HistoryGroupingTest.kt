package com.altarnik88.calculator.ui.history

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.HistoryEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class HistoryGroupingTest {

    @Test
    fun todayAndYesterdayUseCallerLabelsFromStringsXml() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Сегодня", context.getString(R.string.history_today))
        assertEquals("Вчера", context.getString(R.string.history_yesterday))

        val now = Calendar.getInstance().apply {
            set(2026, Calendar.SEPTEMBER, 19, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val day = 86_400_000L
        val entries = listOf(
            HistoryEntry(1, "1+1", "2", "", now),
            HistoryEntry(2, "2+2", "4", "", now - day),
            HistoryEntry(3, "3+3", "6", "", now - 400L * day),
        )
        val groups = groupHistory(
            entries = entries,
            now = now,
            todayLabel = "TODAY",
            yesterdayLabel = "YDAY",
        )
        assertEquals(listOf("TODAY", "YDAY"), groups.map { it.first }.take(2))
        assertEquals("1+1", groups[0].second.single().expression)
        assertEquals("2+2", groups[1].second.single().expression)
    }

    @Test
    fun groupHistoryOrdersNewestFirst() {
        val now = 1_700_000_000_000L
        val older = HistoryEntry(1L, "1+1", "2", "", now - 10_000L)
        val newer = HistoryEntry(2L, "3+3", "6", "", now)
        val groups = groupHistory(
            entries = listOf(older, newer),
            now = now,
            todayLabel = "Сегодня",
            yesterdayLabel = "Вчера",
        )
        val expressions = groups.flatMap { (_, items) -> items.map { it.expression } }
        assertEquals(listOf("3+3", "1+1"), expressions)
    }
}
