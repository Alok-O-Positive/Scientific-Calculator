package com.example.ui.calculator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.HistoryItem
import com.example.data.HistoryRepository
import com.example.math.AngleMode
import com.example.math.MathEvaluator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val angleMode: AngleMode = AngleMode.DEG,
    val isShift: Boolean = false,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val isError: Boolean = false,
    val errorMessage: String? = null
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HistoryRepository

    init {
        val dao = AppDatabase.getDatabase(application).historyDao()
        repository = HistoryRepository(dao)
    }

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    val historyItems: StateFlow<List<HistoryItem>> = repository.allHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onKeyInput(key: String) {
        val currentExpr = _uiState.value.expression
        when (key) {
            "AC" -> clearAll()
            "DEL" -> deleteLast()
            "=" -> evaluateAndSave()
            "2nd" -> _uiState.update { it.copy(isShift = !it.isShift) }
            "DEG", "RAD", "GRAD" -> cycleAngleMode()
            "MC" -> memoryClear()
            "MR" -> memoryRecall()
            "M+" -> memoryAdd()
            "M-" -> memorySubtract()
            "MS" -> memoryStore()
            "+/-" -> toggleSign()
            "%" -> appendInput("%")
            "x²" -> appendInput("^2")
            "x³" -> appendInput("^3")
            "x^y" -> appendInput("^")
            "10^x" -> appendInput("10^")
            "e^x" -> appendInput("e^")
            "1/x" -> appendInput("^(-1)")
            "√" -> appendInput("sqrt(")
            "∛" -> appendInput("cbrt(")
            "sin" -> appendInput(if (_uiState.value.isShift) "asin(" else "sin(")
            "cos" -> appendInput(if (_uiState.value.isShift) "acos(" else "cos(")
            "tan" -> appendInput(if (_uiState.value.isShift) "atan(" else "tan(")
            "sinh" -> appendInput(if (_uiState.value.isShift) "asinh(" else "sinh(")
            "cosh" -> appendInput(if (_uiState.value.isShift) "acosh(" else "cosh(")
            "tanh" -> appendInput(if (_uiState.value.isShift) "atanh(" else "tanh(")
            "asin" -> appendInput("asin(")
            "acos" -> appendInput("acos(")
            "atan" -> appendInput("atan(")
            "sec" -> appendInput("sec(")
            "csc" -> appendInput("csc(")
            "cot" -> appendInput("cot(")
            "ln" -> appendInput("ln(")
            "log" -> appendInput("log(")
            "log2" -> appendInput("log2(")
            "!" -> appendInput("!")
            "π" -> appendInput("π")
            "e" -> appendInput("e")
            "φ" -> appendInput("φ")
            "abs" -> appendInput("abs(")
            else -> appendInput(key)
        }
    }

    private fun appendInput(input: String) {
        val newExpr = _uiState.value.expression + input
        _uiState.update {
            it.copy(
                expression = newExpr,
                isError = false,
                errorMessage = null
            )
        }
        updatePreview(newExpr)
    }

    private fun deleteLast() {
        val curr = _uiState.value.expression
        if (curr.isNotEmpty()) {
            val updated = curr.dropLast(1)
            _uiState.update {
                it.copy(
                    expression = updated,
                    isError = false,
                    errorMessage = null
                )
            }
            updatePreview(updated)
        }
    }

    private fun clearAll() {
        _uiState.update {
            it.copy(
                expression = "",
                previewResult = "",
                isError = false,
                errorMessage = null
            )
        }
    }

    private fun toggleSign() {
        val expr = _uiState.value.expression
        if (expr.isEmpty()) return
        val newExpr = if (expr.startsWith("-")) {
            expr.substring(1)
        } else {
            "-$expr"
        }
        _uiState.update { it.copy(expression = newExpr) }
        updatePreview(newExpr)
    }

    private fun cycleAngleMode() {
        val nextMode = when (_uiState.value.angleMode) {
            AngleMode.DEG -> AngleMode.RAD
            AngleMode.RAD -> AngleMode.GRAD
            AngleMode.GRAD -> AngleMode.DEG
        }
        _uiState.update { it.copy(angleMode = nextMode) }
        updatePreview(_uiState.value.expression)
    }

    private fun updatePreview(expr: String) {
        if (expr.isBlank()) {
            _uiState.update { it.copy(previewResult = "") }
            return
        }
        val result = MathEvaluator.evaluate(expr, _uiState.value.angleMode)
        result.onSuccess { valNum ->
            _uiState.update {
                it.copy(previewResult = MathEvaluator.formatResult(valNum))
            }
        }.onFailure {
            _uiState.update { it.copy(previewResult = "") }
        }
    }

    private fun evaluateAndSave() {
        val expr = _uiState.value.expression
        if (expr.isBlank()) return

        val evalRes = MathEvaluator.evaluate(expr, _uiState.value.angleMode)
        evalRes.onSuccess { valNum ->
            val formatted = MathEvaluator.formatResult(valNum)
            _uiState.update {
                it.copy(
                    expression = formatted,
                    previewResult = "",
                    isError = false,
                    errorMessage = null
                )
            }
            // Save to Room DB
            viewModelScope.launch {
                repository.addHistory(
                    expression = expr,
                    result = formatted,
                    angleMode = _uiState.value.angleMode.name
                )
            }
        }.onFailure { err ->
            _uiState.update {
                it.copy(
                    isError = true,
                    errorMessage = err.message ?: "Invalid Expression"
                )
            }
        }
    }

    // Memory Operations
    private fun getCurrentNumericValue(): Double? {
        val state = _uiState.value
        val expr = state.previewResult.ifEmpty { state.expression }
        return expr.toDoubleOrNull() ?: MathEvaluator.evaluate(expr, state.angleMode).getOrNull()
    }

    private fun memoryClear() {
        _uiState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
    }

    private fun memoryRecall() {
        if (_uiState.value.hasMemory) {
            appendInput(MathEvaluator.formatResult(_uiState.value.memoryValue))
        }
    }

    private fun memoryStore() {
        val num = getCurrentNumericValue()
        if (num != null) {
            _uiState.update { it.copy(memoryValue = num, hasMemory = true) }
        }
    }

    private fun memoryAdd() {
        val num = getCurrentNumericValue()
        if (num != null) {
            val newMem = _uiState.value.memoryValue + num
            _uiState.update { it.copy(memoryValue = newMem, hasMemory = true) }
        }
    }

    private fun memorySubtract() {
        val num = getCurrentNumericValue()
        if (num != null) {
            val newMem = _uiState.value.memoryValue - num
            _uiState.update { it.copy(memoryValue = newMem, hasMemory = true) }
        }
    }

    fun useHistoryItem(item: HistoryItem, insertResultOnly: Boolean) {
        val toInsert = if (insertResultOnly) item.result else item.expression
        appendInput(toInsert)
    }

    fun deleteHistoryItem(item: HistoryItem) {
        viewModelScope.launch { repository.delete(item) }
    }

    fun clearAllHistory() {
        viewModelScope.launch { repository.clearAll() }
    }

    fun toggleFavorite(item: HistoryItem) {
        viewModelScope.launch { repository.toggleFavorite(item) }
    }
}
