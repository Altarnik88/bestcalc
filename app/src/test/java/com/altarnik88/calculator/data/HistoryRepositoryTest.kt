package com.altarnik88.calculator.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.altarnik88.calculator.data.local.CalculatorDatabase
import com.altarnik88.calculator.data.local.RoomHistoryRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.CopyOnWriteArrayList

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [26])
class HistoryRepositoryTest {
    private lateinit var db: CalculatorDatabase
    private lateinit var repo: HistoryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CalculatorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = RoomHistoryRepository(db.historyDao(), db)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun emptyDatabaseListIsEmpty() = runBlocking {
        assertTrue(repo.list().isEmpty())
    }

    @Test
    fun addReturnsIdAndStoresEntry() = runBlocking {
        val id = repo.add("1+1", "2")
        assertTrue(id > 0)
        val entry = repo.list().single()
        assertEquals(id, entry.id)
        assertEquals("1+1", entry.expression)
        assertEquals("2", entry.result)
        assertEquals("", entry.comment)
        assertTrue(entry.createdAt > 0L)
    }

    @Test
    fun addPersistsComment() = runBlocking {
        repo.add("1+1", "2", comment = "Цена")
        assertEquals("Цена", repo.list().single().comment)
    }

    @Test
    fun listOrdersByCreatedAtDescending() = runBlocking {
        repo.add("old", "1", createdAt = 100)
        repo.add("new", "2", createdAt = 200)
        val list = repo.list()
        assertEquals(200L, list[0].createdAt)
        assertEquals(100L, list[1].createdAt)
    }

    @Test
    fun equalCreatedAtOrdersByIdDescending() = runBlocking {
        val first = repo.add("a", "1", createdAt = 50)
        val second = repo.add("b", "2", createdAt = 50)
        assertTrue(second > first)
        val list = repo.list()
        assertEquals(second, list[0].id)
        assertEquals(first, list[1].id)
    }

    @Test
    fun updateCommentDoesNotTouchOtherFields() = runBlocking {
        val id = repo.add("1+1", "2", createdAt = 42)
        val before = repo.list().single()
        repo.updateComment(id, "скидка")
        val after = repo.list().single()
        assertEquals("скидка", after.comment)
        assertEquals(before.expression, after.expression)
        assertEquals(before.result, after.result)
        assertEquals(before.createdAt, after.createdAt)
        assertEquals(before.id, after.id)
    }

    @Test
    fun updateCommentToEmptyClearsComment() = runBlocking {
        val id = repo.add("1+1", "2", comment = "скидка")
        repo.updateComment(id, "")
        assertEquals("", repo.list().single().comment)
    }

    @Test
    fun updateCommentUnknownIdIsNoOp() = runBlocking {
        repo.add("1+1", "2", createdAt = 1)
        val before = repo.list()
        repo.updateComment(999_999, "x")
        assertEquals(before, repo.list())
    }

    @Test
    fun removeDeletesOnlyThatRow() = runBlocking {
        val keep = repo.add("keep", "1", createdAt = 1)
        val drop = repo.add("drop", "2", createdAt = 2)
        repo.remove(drop)
        val list = repo.list()
        assertEquals(1, list.size)
        assertEquals(keep, list.single().id)
        assertEquals("keep", list.single().expression)
    }

    @Test
    fun removeUnknownIdIsNoOp() = runBlocking {
        repo.add("1+1", "2", createdAt = 1)
        val before = repo.list()
        repo.remove(999_999)
        assertEquals(before, repo.list())
    }

    @Test
    fun clearEmptiesHistory() = runBlocking {
        repo.add("1", "1", createdAt = 1)
        repo.add("2", "2", createdAt = 2)
        repo.clear()
        assertTrue(repo.list().isEmpty())
    }

    @Test
    fun clearOnEmptyDoesNotThrow() = runBlocking {
        repo.clear()
        assertTrue(repo.list().isEmpty())
    }

    @Test
    fun duplicateExpressionsAreSeparateRows() = runBlocking {
        val a = repo.add("0.79 * 3", "2.37", createdAt = 1)
        val b = repo.add("0.79 * 3", "2.37", createdAt = 2)
        assertNotEquals(a, b)
        val list = repo.list()
        assertEquals(2, list.size)
        assertEquals(setOf(a, b), list.map { it.id }.toSet())
    }

    @Test
    fun exactlyFiveHundredAddsKeepsFiveHundred() = runBlocking {
        fill(500)
        assertEquals(500, repo.list().size)
    }

    @Test
    fun fiveHundredAndFirstAddKeepsSizeAtCap() = runBlocking {
        fill(501)
        assertEquals(500, repo.list().size)
    }

    @Test
    fun fiveHundredAndFirstEvictsOldestKeepsNewest() = runBlocking {
        fill(500)
        repo.add("newest", "x", createdAt = 10_000L)
        val list = repo.list()
        assertEquals(500, list.size)
        assertTrue(list.none { it.expression == "1" })
        assertTrue(list.any { it.expression == "newest" })
    }

    @Test
    fun sixHundredAddsKeepLastFiveHundred() = runBlocking {
        fill(600)
        val list = repo.list()
        assertEquals(500, list.size)
        assertEquals((600 downTo 101).map { it.toString() }, list.map { it.expression })
        assertTrue(list.none { it.expression == "1" })
    }

    @Test
    fun sizeNeverExceedsMaxAfterOverflowAdds() = runBlocking {
        fill(500)
        repeat(7) { i ->
            repo.add("extra$i", "x", createdAt = 1_000L + i)
            assertEquals(HistoryRepository.MAX_ENTRIES, repo.list().size)
        }
    }

    @Test
    fun fifoWithEqualCreatedAtEvictsSmallerId() = runBlocking {
        repeat(500) { i ->
            repo.add("e$i", "r$i", createdAt = 1L)
        }
        val smallestId = repo.list().minOf { it.id }
        repo.add("new", "x", createdAt = 1L)
        val after = repo.list()
        assertEquals(500, after.size)
        assertTrue(after.none { it.id == smallestId })
        assertTrue(after.any { it.expression == "new" })
    }

    @Test
    fun removeNotOldestThenAddKeepsOriginalOldest() = runBlocking {
        fill(500)
        val oldest = repo.list().last()
        val notOldest = repo.list()[100]
        repo.remove(notOldest.id)
        repo.add("new", "n", createdAt = 10_000L)
        val after = repo.list()
        assertEquals(500, after.size)
        assertTrue(after.any { it.id == oldest.id })
        assertTrue(after.any { it.expression == "new" })
        assertTrue(after.none { it.id == notOldest.id })
    }

    @Test
    fun blankExpressionOrResultRejected() = runBlocking {
        try {
            repo.add("", "1")
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertEquals(0, repo.list().size)
        }
        try {
            repo.add("1", "  ")
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertEquals(0, repo.list().size)
        }
    }

    @Test
    fun addCommentOver200IsClamped() = runBlocking {
        val long = "x".repeat(250)
        repo.add("1+1", "2", comment = long)
        val stored = repo.list().single().comment
        assertEquals(HistoryRepository.MAX_COMMENT, stored.length)
        assertEquals("x".repeat(200), stored)
    }

    @Test
    fun addCommentExactly200IsUnchanged() = runBlocking {
        val exact = "я".repeat(200)
        repo.add("1+1", "2", comment = exact)
        assertEquals(exact, repo.list().single().comment)
    }

    @Test
    fun updateCommentOver200IsClamped() = runBlocking {
        val id = repo.add("1+1", "2")
        repo.updateComment(id, "y".repeat(201))
        val stored = repo.list().single().comment
        assertEquals(200, stored.length)
        assertEquals("y".repeat(200), stored)
    }

    @Test
    fun observeFirstSnapshotIsEmpty() = runBlocking {
        val first = withTimeout(5_000) { repo.observe().first() }
        assertTrue(first.isEmpty())
    }

    @Test
    fun observeEmitsAfterMutations() = runBlocking {
        val id = repo.add("1+1", "2", createdAt = 1)
        assertEquals("1+1", awaitObserve { it.size == 1 }.single().expression)
        repo.updateComment(id, "c")
        assertEquals("c", awaitObserve { it.size == 1 && it[0].comment == "c" }.single().comment)
        repo.remove(id)
        assertTrue(awaitObserve { it.isEmpty() }.isEmpty())
        repo.add("3", "3", createdAt = 2)
        assertEquals(1, awaitObserve { it.size == 1 }.size)
        repo.clear()
        assertTrue(awaitObserve { it.isEmpty() }.isEmpty())
    }

    @Test
    fun observeNeverSeesFiveHundredAndOneRows() = runBlocking {
        val sizes = CopyOnWriteArrayList<Int>()
        val job = CoroutineScope(Dispatchers.Default).launch {
            repo.observe().collect { sizes.add(it.size) }
        }
        try {
            fill(501)
            withTimeout(5_000) { awaitObserve { it.size == 500 } }
            assertTrue(sizes.none { it == 501 })
            assertEquals(500, repo.list().size)
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun newRepositoryOnSameDatabaseSeesRows() = runBlocking {
        val id = repo.add("1+1", "2", createdAt = 10L)
        val other = RoomHistoryRepository(db.historyDao(), db)
        val list = other.list()
        assertEquals(1, list.size)
        assertEquals(id, list[0].id)
        assertEquals("1+1", list[0].expression)
        assertEquals("2", list[0].result)
        assertEquals(10L, list[0].createdAt)
    }

    @Test
    fun explicitCreatedAtIsStored() = runBlocking {
        repo.add("1+1", "2", createdAt = 123456789L)
        assertEquals(123456789L, repo.list().single().createdAt)
    }

    private suspend fun fill(count: Int) {
        repeat(count) { i ->
            val n = i + 1
            repo.add(n.toString(), n.toString(), createdAt = n.toLong())
        }
    }

    private suspend fun awaitObserve(predicate: (List<HistoryEntry>) -> Boolean): List<HistoryEntry> {
        return withTimeout(10_000) {
            repo.observe().first(predicate)
        }
    }
}
