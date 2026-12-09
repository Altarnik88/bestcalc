package com.altarnik88.calculator.ui.calculator

import androidx.lifecycle.SavedStateHandle
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.data.HistoryRepository
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.data.SettingsRepository
import com.altarnik88.calculator.engine.AngleUnit
import com.altarnik88.calculator.engine.EvalConfig
import com.altarnik88.calculator.engine.EvalResult
import com.altarnik88.calculator.engine.evaluate
import com.altarnik88.calculator.engine.preview
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun historyStartsEmpty() = runTest {
        val history = FakeHistoryRepository()
        val vm = createVm(history = history)
        assertTrue(vm.history.value.isEmpty())
        assertTrue(history.list().isEmpty())
    }

    @Test
    fun equalsWritesHistoryOnSuccess() = runTest {
        val history = FakeHistoryRepository()
        val vm = createVm(history = history)
        vm.insert("1")
        vm.insert("+")
        vm.insert("1")
        vm.evaluateEquals()
        val stored = history.list()
        assertEquals(1, stored.size)
        assertEquals("1+1", stored.single().expression)
        assertEquals("2", stored.single().result)
        assertEquals("2", vm.result.value)
    }

    @Test
    fun failedEvaluateDoesNotWriteHistory() = runTest {
        val history = FakeHistoryRepository()
        val vm = createVm(history = history)
        vm.insert("1")
        vm.insert("÷")
        vm.insert("0")
        vm.evaluateEquals()
        assertTrue(history.list().isEmpty())
        assertEquals("1÷0", vm.expression.value)
        assertTrue(!vm.error.value.isNullOrBlank())
    }

    @Test
    fun backspaceDeletesLeftOfCaret() = runTest {
        val vm = createVm()
        vm.insert("1")
        vm.insert("2")
        vm.insert("3")
        vm.setCaret(2)
        vm.backspace()
        assertEquals("13", vm.expression.value)
        assertEquals(1, vm.caret.value)
    }

    @Test
    fun insertAtCaret() = runTest {
        val vm = createVm()
        vm.insert("1")
        vm.insert("3")
        vm.setCaret(1)
        vm.insert("2")
        assertEquals("123", vm.expression.value)
        assertEquals(2, vm.caret.value)
    }

    @Test
    fun angleCyclesRadDegGrad() = runTest {
        val vm = createVm()
        assertEquals(AngleUnit.RAD, vm.angle.value)
        vm.cycleAngle()
        assertEquals(AngleUnit.DEG, vm.angle.value)
        vm.cycleAngle()
        assertEquals(AngleUnit.GRAD, vm.angle.value)
        vm.cycleAngle()
        assertEquals(AngleUnit.RAD, vm.angle.value)
    }

    @Test
    fun functionKeyInsertsOpeningParen() = runTest {
        val vm = createVm()
        vm.insert("sin")
        assertEquals("sin(", vm.expression.value)
    }

    @Test
    fun tooLongExpressionIsRejected() = runTest {
        val vm = createVm()
        val chunk = "1".repeat(CalculatorViewModel.MAX_EXPRESSION)
        vm.insertExpression(chunk)
        vm.insert("2")
        assertEquals(chunk, vm.expression.value)
        assertEquals(CalculatorViewModel.TOO_LONG, vm.error.value)
    }

    @Test
    fun clearThenSecondClearRestoresLastExpression() = runTest {
        val vm = createVm()
        vm.insert("1")
        vm.insert("+")
        vm.insert("2")
        vm.setCaret(1)
        vm.clear()
        assertEquals("", vm.expression.value)
        assertEquals(0, vm.caret.value)
        vm.clear()
        assertEquals("1+2", vm.expression.value)
        assertEquals(1, vm.caret.value)
    }

    @Test
    fun pasteInsertsClipboardNumbersAtCaret() = runTest {
        val vm = createVm()
        vm.insert("1")
        vm.insert("3")
        vm.setCaret(1)
        vm.paste("€ 2.5")
        assertEquals("12.53", vm.expression.value)
        assertEquals(4, vm.caret.value)
        vm.paste("нет")
        assertEquals("12.53", vm.expression.value)
    }

    @Test
    fun trigDetectionFollowsSinCosTanFamily() {
        assertTrue(expressionHasTrig("sin(1)"))
        assertTrue(expressionHasTrig("2+cos(0)"))
        assertTrue(expressionHasTrig("asn(0.5)"))
        assertTrue(expressionHasTrig("acs(0)+atn(1)+tan(2)"))
        assertFalse(expressionHasTrig("1+2"))
        assertFalse(expressionHasTrig("ln(2)+lg(10)+√(4)"))
        assertFalse(expressionHasTrig("cosine"))
    }

    @Test
    fun incompleteExpressionPreviewIsBlankNotZero() = runTest {
        val vm = createVm()
        vm.insert("1")
        vm.insert("+")
        assertEquals("1+", vm.expression.value)
        assertEquals("", vm.result.value)
        assertTrue(vm.error.value.isNullOrBlank())
        assertEquals("", idleResultTitle(vm.result.value, vm.expression.value))
    }

    @Test
    fun blankExpressionKeepsEmptyResultForIdlePlaceholder() = runTest {
        val vm = createVm()
        assertEquals("", vm.result.value)
        assertEquals("0", idleResultTitle(vm.result.value, vm.expression.value))
    }

    @Test
    fun clipboardInsertCapsBeforeParse() {
        val huge = "9".repeat(CalculatorViewModel.MAX_EXPRESSION + 2048)
        val kept = clipboardInsert(huge)
        assertTrue(kept.length <= CalculatorViewModel.MAX_EXPRESSION)
        assertEquals(CalculatorViewModel.MAX_EXPRESSION, kept.length)
    }

    @Test
    fun pasteHugeClipboardDoesNotGrowPastMax() = runTest {
        val vm = createVm()
        vm.paste("7".repeat(20_000))
        assertTrue(vm.expression.value.length <= CalculatorViewModel.MAX_EXPRESSION)
        assertTrue(vm.expression.value.all { it == '7' })
    }

    @Test
    fun clipboardInsertKeepsFunctionTokensWithoutSuffixCopy() {
        assertEquals("sin(2)+cos(1)", clipboardInsert("sin(2)+cos(1)"))
        assertEquals("1.5", clipboardInsert("€ 1,5"))
    }

    @Test
    fun historyAddFailureDoesNotCrashEquals() = runTest {
        val history = ThrowingHistoryRepository()
        val vm = createVm(history = history)
        vm.insert("1")
        vm.insert("+")
        vm.insert("1")
        vm.evaluateEquals()
        assertEquals("2", vm.result.value)
        assertTrue(vm.error.value.isNullOrBlank())
    }

    @Test
    fun restoresExpressionCaretAndAngleFromSavedState() = runTest {
        val handle = SavedStateHandle(
            mapOf(
                CalculatorViewModel.KEY_EXPRESSION to "sin(1)",
                CalculatorViewModel.KEY_CARET to 4,
                CalculatorViewModel.KEY_ANGLE to "DEG",
            ),
        )
        val vm = createVm(savedStateHandle = handle)
        assertEquals("sin(1)", vm.expression.value)
        assertEquals(4, vm.caret.value)
        assertEquals(AngleUnit.DEG, vm.angle.value)
    }

    @Test
    fun restoredExpressionRefreshesPreview() = runTest {
        val handle = SavedStateHandle(
            mapOf(CalculatorViewModel.KEY_EXPRESSION to "1+1"),
        )
        val vm = createVm(savedStateHandle = handle)
        assertEquals("1+1", vm.expression.value)
        assertEquals(3, vm.caret.value)
        assertEquals("2", vm.result.value)
    }

    @Test
    fun typingPersistsExpressionCaretAndAngle() = runTest {
        val handle = SavedStateHandle()
        val vm = createVm(savedStateHandle = handle)
        vm.insert("9")
        assertEquals("9", handle.get<String>(CalculatorViewModel.KEY_EXPRESSION))
        assertEquals(1, handle.get<Int>(CalculatorViewModel.KEY_CARET))
        vm.cycleAngle()
        assertEquals("DEG", handle.get<String>(CalculatorViewModel.KEY_ANGLE))
    }

    @Test
    fun restoredCaretIsCoercedToExpressionLength() = runTest {
        val handle = SavedStateHandle(
            mapOf(
                CalculatorViewModel.KEY_EXPRESSION to "ab",
                CalculatorViewModel.KEY_CARET to 99,
            ),
        )
        val vm = createVm(savedStateHandle = handle)
        assertEquals("ab", vm.expression.value)
        assertEquals(2, vm.caret.value)
    }

    @Test
    fun invalidSavedAngleFallsBackToRad() = runTest {
        val handle = SavedStateHandle(
            mapOf(CalculatorViewModel.KEY_ANGLE to "NOPE"),
        )
        val vm = createVm(savedStateHandle = handle)
        assertEquals(AngleUnit.RAD, vm.angle.value)
    }

    @Test
    fun vibrationAndKeepAwakeDoNotRefreshPreview() = runTest {
        var previews = 0
        val vm = createVm(
            previewFn = { expr, cfg ->
                previews++
                preview(expr, cfg)
            },
        )
        vm.insert("1")
        vm.insert("+")
        vm.insert("1")
        val afterInsert = previews
        assertTrue(afterInsert >= 1)
        assertEquals("2", vm.result.value)
        vm.setSettings(vm.settings.value.copy(vibrationMs = 80))
        vm.setSettings(vm.settings.value.copy(keepAwake = true))
        assertEquals(afterInsert, previews)
        assertEquals("2", vm.result.value)
        vm.setSettings(vm.settings.value.copy(maxFractionDigits = 2))
        assertTrue(previews > afterInsert)
    }

    @Test
    fun settingsWritesAreDebounced() = runTest {
        val testDispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(testDispatcher)
        val repo = FakeSettingsRepository()
        val vm = createVm(settings = repo, computationDispatcher = testDispatcher)
        vm.setSettings(Settings(vibrationMs = 10))
        vm.setSettings(Settings(vibrationMs = 40))
        vm.setSettings(Settings(vibrationMs = 70))
        assertEquals(0, repo.persistCount)
        advanceTimeBy(CalculatorViewModel.SETTINGS_WRITE_DEBOUNCE_MS - 1)
        runCurrent()
        assertEquals(0, repo.persistCount)
        advanceTimeBy(1)
        runCurrent()
        assertEquals(1, repo.persistCount)
        assertEquals(70, repo.get().vibrationMs)
    }

    @Test
    fun evaluateEqualsSwallowsThrownError() = runTest {
        val history = FakeHistoryRepository()
        val vm = createVm(
            history = history,
            evaluateFn = { _, _ -> throw StackOverflowError("deep") },
        )
        vm.insert("1")
        vm.evaluateEquals()
        assertTrue(history.list().isEmpty())
        assertEquals("1", vm.expression.value)
        assertTrue(!vm.error.value.isNullOrBlank())
    }

    @Test
    fun settingsObserveIoExceptionDoesNotCrash() = runTest {
        val vm = createVm(settings = FailingSettingsRepository())
        assertEquals(Settings(), vm.settings.value)
    }

    @Test
    fun historyObserveIoExceptionDoesNotCrash() = runTest {
        val vm = createVm(history = FailingHistoryRepository())
        assertTrue(vm.history.value.isEmpty())
    }

    @Test
    fun digitAfterEqualsStartsNewExpression() = runTest {
        val vm = createVm()
        "2400×0.85".forEach { vm.insert(it.toString()) }
        vm.evaluateEquals()
        assertEquals("2 040", vm.result.value.replace('\u00A0', ' ').replace('\u202F', ' '))
        vm.insert("2")
        assertEquals("2", vm.expression.value)
    }

    @Test
    fun operatorAfterEqualsKeepsExtendingExpression() = runTest {
        val vm = createVm()
        "1+1".forEach { vm.insert(it.toString()) }
        vm.evaluateEquals()
        vm.insert("×")
        vm.insert("3")
        assertEquals("1+1×3", vm.expression.value)
    }

    @Test
    fun functionAfterEqualsStartsNewExpression() = runTest {
        val vm = createVm()
        "2+2".forEach { vm.insert(it.toString()) }
        vm.evaluateEquals()
        vm.insert("sin(")
        assertEquals("sin(", vm.expression.value)
    }

    @Test
    fun digitAfterFailedEqualsStartsNewExpression() = runTest {
        val vm = createVm()
        "1÷0".forEach { vm.insert(it.toString()) }
        vm.evaluateEquals()
        vm.insert("7")
        assertEquals("7", vm.expression.value)
    }

    private fun createVm(
        history: HistoryRepository = FakeHistoryRepository(),
        settings: SettingsRepository = FakeSettingsRepository(),
        savedStateHandle: SavedStateHandle = SavedStateHandle(),
        computationDispatcher: CoroutineDispatcher = dispatcher,
        previewFn: (String, EvalConfig) -> EvalResult = ::preview,
        evaluateFn: (String, EvalConfig) -> EvalResult = ::evaluate,
    ) = CalculatorViewModel(
        historyRepository = history,
        settingsRepository = settings,
        savedStateHandle = savedStateHandle,
        computationDispatcher = computationDispatcher,
        previewFn = previewFn,
        evaluateFn = evaluateFn,
    )
}

private class ThrowingHistoryRepository : FakeHistoryRepository() {
    override suspend fun add(
        expression: String,
        result: String,
        comment: String,
        createdAt: Long,
    ): Long = throw IllegalStateException("disk")
}

private open class FakeHistoryRepository : HistoryRepository {
    private val items = MutableStateFlow<List<HistoryEntry>>(emptyList())
    private var nextId = 1L

    override fun observe(): Flow<List<HistoryEntry>> = items.asStateFlow()

    override suspend fun list(): List<HistoryEntry> = items.value

    open override suspend fun add(
        expression: String,
        result: String,
        comment: String,
        createdAt: Long,
    ): Long {
        val id = nextId++
        items.value = listOf(HistoryEntry(id, expression, result, comment, createdAt)) + items.value
        return id
    }

    override suspend fun updateComment(id: Long, comment: String) {
        items.value = items.value.map { if (it.id == id) it.copy(comment = comment) else it }
    }

    override suspend fun remove(id: Long) {
        items.value = items.value.filterNot { it.id == id }
    }

    override suspend fun clear() {
        items.value = emptyList()
    }
}

private class FakeSettingsRepository(
    initial: Settings = Settings(),
) : SettingsRepository {
    private val state = MutableStateFlow(initial)
    var persistCount: Int = 0
        private set
    override fun observe(): Flow<Settings> = state.asStateFlow()
    override suspend fun get(): Settings = state.value
    override suspend fun set(settings: Settings) {
        persistCount++
        state.value = settings
    }
}

private class FailingSettingsRepository : SettingsRepository {
    override fun observe(): Flow<Settings> = flow { throw IOException("datastore") }
    override suspend fun get(): Settings = Settings()
    override suspend fun set(settings: Settings) = Unit
}

private class FailingHistoryRepository : HistoryRepository {
    override fun observe(): Flow<List<HistoryEntry>> = flow { throw IOException("room") }
    override suspend fun list(): List<HistoryEntry> = emptyList()
    override suspend fun add(
        expression: String,
        result: String,
        comment: String,
        createdAt: Long,
    ): Long = 0L
    override suspend fun updateComment(id: Long, comment: String) = Unit
    override suspend fun remove(id: Long) = Unit
    override suspend fun clear() = Unit

}
