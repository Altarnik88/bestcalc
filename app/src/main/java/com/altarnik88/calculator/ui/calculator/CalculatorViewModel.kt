package com.altarnik88.calculator.ui.calculator

import android.content.res.Resources
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.HistoryEntry
import com.altarnik88.calculator.data.HistoryRepository
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.data.SettingsRepository
import com.altarnik88.calculator.engine.AngleUnit
import com.altarnik88.calculator.engine.EvalConfig
import com.altarnik88.calculator.engine.EvalResult
import com.altarnik88.calculator.engine.evaluate
import com.altarnik88.calculator.engine.preview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CalculatorViewModel(
    private val historyRepository: HistoryRepository,
    private val settingsRepository: SettingsRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val computationDispatcher: CoroutineDispatcher = Dispatchers.Default,
    resources: Resources? = null,
    private val previewFn: (String, EvalConfig) -> EvalResult = ::preview,
    private val evaluateFn: (String, EvalConfig) -> EvalResult = ::evaluate,
) : ViewModel() {

    private val caretKeyPresent = savedStateHandle.contains(KEY_CARET)
    val expression: StateFlow<String> = savedStateHandle.getStateFlow(KEY_EXPRESSION, "")
    val caret: StateFlow<Int> = savedStateHandle.getStateFlow(KEY_CARET, 0)

    private val _angle = MutableStateFlow(parseAngle(savedStateHandle.get<String>(KEY_ANGLE)))
    val angle: StateFlow<AngleUnit> = _angle.asStateFlow()

    private val _result = MutableStateFlow("")
    val result: StateFlow<String> = _result.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _settings = MutableStateFlow(Settings())
    val settings: StateFlow<Settings> = _settings.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    private val _undoClearAvailable = MutableStateFlow(false)
    val undoClearAvailable: StateFlow<Boolean> = _undoClearAvailable.asStateFlow()

    private val tooLongText: String =
        resources?.getString(R.string.expression_too_long) ?: TOO_LONG

    private var clearedExpression: String? = null
    private var clearedCaret: Int = 0
    private var previewJob: Job? = null
    private var evaluateJob: Job? = null
    private var persistJob: Job? = null

    init {
        val expr = expression.value
        val restoredCaret = if (caretKeyPresent) caret.value else expr.length
        savedStateHandle[KEY_CARET] = restoredCaret.coerceIn(0, expr.length)
        savedStateHandle[KEY_ANGLE] = _angle.value.name

        viewModelScope.launch {
            settingsRepository.observe()
                .catch { emit(_settings.value) }
                .collect { incoming ->
                    val previous = _settings.value
                    _settings.value = incoming
                    if (previous.maxFractionDigits != incoming.maxFractionDigits) {
                        refreshPreview()
                    }
                }
        }
        viewModelScope.launch {
            historyRepository.observe()
                .catch { emit(_history.value) }
                .collect { entries ->
                    _history.value = entries
                }
        }
        if (expr.isNotBlank()) {
            refreshPreview()
        }
    }

    /**
     * True right after a successful "=" while the expression is untouched. A digit, bracket or
     * function then starts a new expression instead of gluing onto the old one
     * (e.g. "2400×0.85" "=" "2" used to become "2400×0.852"). Operators keep extending it.
     */
    private var freshAfterEquals = false

    fun insert(token: String) {
        if (freshAfterEquals && startsNewExpression(token)) {
            setExpr("", 0)
            _result.value = ""
            _error.value = null
        }
        freshAfterEquals = false
        putAtCaret(mappedInsert(token))
    }

    fun backspace() {
        freshAfterEquals = false
        val expr = expression.value
        val caretPos = caret.value
        if (caretPos <= 0) return
        setExpr(expr.removeRange(caretPos - 1, caretPos), caretPos - 1)
        refreshPreview()
    }

    fun clear() {
        freshAfterEquals = false
        val expr = expression.value
        if (expr.isEmpty()) {
            undoClear()
            return
        }
        clearedExpression = expr
        clearedCaret = caret.value
        _undoClearAvailable.value = true
        setExpr("", 0)
        _result.value = ""
        _error.value = null
        previewJob?.cancel()
    }

    fun undoClear() {
        val restored = clearedExpression ?: return
        setExpr(restored, clearedCaret.coerceIn(0, restored.length))
        clearedExpression = null
        _undoClearAvailable.value = false
        refreshPreview()
    }

    fun setCaret(index: Int) {
        if (index != caret.value) freshAfterEquals = false
        savedStateHandle[KEY_CARET] = index.coerceIn(0, expression.value.length)
    }

    fun cycleAngle() {
        val next = when (_angle.value) {
            AngleUnit.RAD -> AngleUnit.DEG
            AngleUnit.DEG -> AngleUnit.GRAD
            AngleUnit.GRAD -> AngleUnit.RAD
        }
        _angle.value = next
        savedStateHandle[KEY_ANGLE] = next.name
        refreshPreview()
    }

    fun evaluateEquals() {
        val expr = expression.value
        if (expr.isBlank()) return
        val cfg = config()
        previewJob?.cancel()
        evaluateJob?.cancel()
        evaluateJob = viewModelScope.launch {
            val r = withContext(computationDispatcher) {
                safeEngine { evaluateFn(expr, cfg) }
            }
            withContext(Dispatchers.Main.immediate) {
                when (r) {
                    is EvalResult.Ok -> {
                        if (expression.value == expr) {
                            _result.value = r.formatted
                            _error.value = null
                            freshAfterEquals = true
                        }
                    }
                    is EvalResult.Err -> {
                        if (expression.value == expr) {
                            _error.value = r.message
                            freshAfterEquals = true
                        }
                    }
                }
            }
            if (r is EvalResult.Ok) {
                try {
                    historyRepository.add(expression = expr, result = r.formatted)
                } catch (t: Throwable) {
                    if (t is CancellationException) throw t
                }
            }
        }
    }

    fun insertExpression(formula: String) {
        if (formula.length > MAX_EXPRESSION) {
            _error.value = tooLongText
            return
        }
        discardUndoClear()
        setExpr(formula, formula.length)
        refreshPreview()
    }

    fun insertResult(value: String) {
        freshAfterEquals = false
        putAtCaret(value)
    }

    fun paste(raw: String) {
        freshAfterEquals = false
        val chunk = clipboardInsert(raw)
        if (chunk.isEmpty()) return
        putAtCaret(chunk)
    }

    fun updateComment(id: Long, comment: String) {
        viewModelScope.launch {
            try {
                historyRepository.updateComment(id, comment.take(MAX_COMMENT))
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
            }
        }
    }

    fun remove(id: Long) {
        viewModelScope.launch {
            try {
                historyRepository.remove(id)
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            try {
                historyRepository.clear()
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
            }
        }
    }

    fun setSettings(settings: Settings) {
        val previous = _settings.value
        _settings.value = settings
        if (previous.maxFractionDigits != settings.maxFractionDigits) {
            refreshPreview()
        }
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(SETTINGS_WRITE_DEBOUNCE_MS)
            try {
                settingsRepository.set(settings)
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
            }
        }
    }

    private fun putAtCaret(chunk: String) {
        val expr = expression.value
        val caretPos = caret.value.coerceIn(0, expr.length)
        if (expr.length + chunk.length > MAX_EXPRESSION) {
            _error.value = tooLongText
            return
        }
        discardUndoClear()
        setExpr(expr.substring(0, caretPos) + chunk + expr.substring(caretPos), caretPos + chunk.length)
        refreshPreview()
    }

    private fun discardUndoClear() {
        clearedExpression = null
        _undoClearAvailable.value = false
    }

    private fun setExpr(expr: String, caretPos: Int) {
        savedStateHandle[KEY_EXPRESSION] = expr
        savedStateHandle[KEY_CARET] = caretPos.coerceIn(0, expr.length)
    }

    private fun config(): EvalConfig =
        EvalConfig(angle = _angle.value, maxFractionDigits = _settings.value.maxFractionDigits)

    private fun refreshPreview() {
        previewJob?.cancel()
        val expr = expression.value
        if (expr.isBlank()) {
            _result.value = ""
            _error.value = null
            return
        }
        val cfg = config()
        previewJob = viewModelScope.launch {
            val r = withContext(computationDispatcher) {
                safeEngine { previewFn(expr, cfg) }
            }
            withContext(Dispatchers.Main.immediate) {
                applyPreview(r)
            }
        }
    }

    private fun applyPreview(r: EvalResult) {
        when (r) {
            is EvalResult.Ok -> {
                _result.value = r.formatted
                _error.value = null
            }
            is EvalResult.Err -> {
                _result.value = ""
                _error.value = if (r.code == "SYNTAX" || r.code == "ERROR") null else r.message
            }
        }
    }

    private fun safeEngine(block: () -> EvalResult): EvalResult {
        return try {
            block()
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            val message = t.message?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
            EvalResult.Err("ERROR", message)
        }
    }

    class Factory(
        private val historyRepository: HistoryRepository,
        private val settingsRepository: SettingsRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val app = extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
            return CalculatorViewModel(
                historyRepository = historyRepository,
                settingsRepository = settingsRepository,
                savedStateHandle = extras.createSavedStateHandle(),
                resources = app?.resources,
            ) as T
        }
    }

    companion object {
        const val MAX_EXPRESSION: Int = 4096
        const val MAX_COMMENT: Int = 200
        const val TOO_LONG: String = "Слишком длинное выражение"
        const val KEY_EXPRESSION: String = "expression"
        const val KEY_CARET: String = "caret"
        const val KEY_ANGLE: String = "angle"
        const val SETTINGS_WRITE_DEBOUNCE_MS: Long = 150L

        private fun parseAngle(raw: String?): AngleUnit =
            raw?.let { runCatching { AngleUnit.valueOf(it) }.getOrNull() } ?: AngleUnit.RAD
    }
}

internal fun mappedInsert(token: String): String = when (token) {
    "sin", "cos", "tan", "asn", "acs", "atn", "ln", "lg", "√" -> "$token("
    else -> token
}

private val CLIPBOARD_FUN_NAMES = listOf("sin", "cos", "tan", "asn", "acs", "atn", "ln", "lg")

internal fun clipboardInsert(
    raw: String,
    maxLen: Int = CalculatorViewModel.MAX_EXPRESSION,
): String {
    if (raw.isBlank()) return ""
    val s = if (raw.length > maxLen) raw.substring(0, maxLen) else raw
    val kept = buildString {
        var i = 0
        while (i < s.length) {
            val name = clipboardNameAt(s, i)
            val nameEnd = i + (name?.length ?: 0)
            val letterBefore = i > 0 && s[i - 1].isLetter()
            val letterAfter = name != null && nameEnd < s.length && s[nameEnd].isLetter()
            if (name != null && !letterBefore && !letterAfter) {
                append(name.lowercase())
                i = nameEnd
                continue
            }
            val ch = s[i]
            when {
                ch.isDigit() -> append(ch)
                ch == '.' || ch == ',' -> append('.')
                ch == '*' -> append('×')
                ch == '/' -> append('÷')
                ch == '-' || ch == '−' -> append('−')
                ch in " +×÷^%()!π√" -> if (ch != ' ') append(ch)
                ch == 'e' && !letterBefore && (i + 1 == s.length || !s[i + 1].isLetter()) -> append('e')
            }
            i++
        }
    }
    val hasValue = kept.any { it.isDigit() } || kept.contains('π') || kept.contains('e')
    return if (hasValue) kept else ""
}

private fun clipboardNameAt(s: String, index: Int): String? {
    for (name in CLIPBOARD_FUN_NAMES) {
        if (s.startsWith(name, index, ignoreCase = true)) return name
    }
    return null
}

/** Tokens that begin a new operand; after "=" they start a fresh expression. */
internal fun startsNewExpression(token: String): Boolean {
    val c = token.firstOrNull() ?: return false
    return c.isDigit() || c == '.' || c == '(' || c.isLetter() || c == 'π' || c == '√'
}
