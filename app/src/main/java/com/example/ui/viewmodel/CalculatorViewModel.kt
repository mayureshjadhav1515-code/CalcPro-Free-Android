package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryRepository
import com.example.data.preferences.PreferencesRepository
import com.example.domain.math.AngleMode
import com.example.domain.math.CalcErrorType
import com.example.domain.math.EvaluationResult
import com.example.domain.math.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val previewResult: String = "",
    val finalResult: String = "",
    val lastAnswer: String = "0",
    val errorType: CalcErrorType? = null,
    val angleMode: AngleMode = AngleMode.DEG,
    val justEvaluated: Boolean = false
)

class CalculatorViewModel(
    private val historyRepository: HistoryRepository,
    private val preferencesRepository: PreferencesRepository? = null,
    private val toolType: String = "Standard"
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        if (preferencesRepository != null) {
            viewModelScope.launch {
                preferencesRepository.preferencesFlow.collect { prefs ->
                    _uiState.update { state ->
                        val updated = state.copy(angleMode = prefs.angleMode)
                        recomputePreview(updated)
                    }
                }
            }
        }
    }

    fun setAngleMode(mode: AngleMode) {
        _uiState.update { state ->
            recomputePreview(state.copy(angleMode = mode))
        }
        if (preferencesRepository != null) {
            viewModelScope.launch {
                preferencesRepository.setAngleMode(mode)
            }
        }
    }

    fun toggleAngleMode() {
        val next = if (_uiState.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        setAngleMode(next)
    }

    fun appendDigitOrSymbol(token: String) {
        _uiState.update { current ->
            val operators = setOf("+", "−", "×", "÷", "^")
            val isBinaryOp = token in operators
            var expr = current.expression

            if (current.justEvaluated) {
                expr = if (isBinaryOp || token == "%" || token == "!" || token == "²" || token == "³") {
                    current.finalResult.ifEmpty { current.expression }
                } else {
                    ""
                }
            }

            // Prevent double binary operators (replace trailing operator with new one)
            if (isBinaryOp) {
                if (expr.isEmpty()) {
                    if (token == "−") {
                        return@update recomputePreview(
                            current.copy(expression = "−", justEvaluated = false, errorType = null)
                        )
                    }
                    return@update current
                }
                val lastChar = expr.last().toString()
                if (lastChar in operators) {
                    expr = expr.dropLast(1)
                }
            }

            // Prevent multiple dots in the same numeric segment
            if (token == ".") {
                val lastNumberSegment = expr.takeLastWhile { it.isDigit() || it == '.' }
                if (lastNumberSegment.contains(".")) {
                    return@update current
                }
                if (lastNumberSegment.isEmpty()) {
                    expr += "0"
                }
            }

            val nextExpr = expr + token
            recomputePreview(
                current.copy(
                    expression = nextExpr,
                    finalResult = "",
                    errorType = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun appendFunction(funcPrefix: String) {
        _uiState.update { current ->
            val base = if (current.justEvaluated) "" else current.expression
            recomputePreview(
                current.copy(
                    expression = base + funcPrefix,
                    finalResult = "",
                    errorType = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun toggleSign() {
        _uiState.update { current ->
            val expr = if (current.justEvaluated && current.finalResult.isNotEmpty()) {
                current.finalResult
            } else {
                current.expression
            }
            if (expr.isEmpty()) {
                return@update recomputePreview(
                    current.copy(expression = "−", justEvaluated = false, errorType = null)
                )
            }
            val toggled = if (expr.startsWith("−") || expr.startsWith("-")) {
                expr.drop(1)
            } else if (expr.all { it.isDigit() || it == '.' }) {
                "−$expr"
            } else {
                // Wrap tail number or negate whole expression
                val tailDigits = expr.takeLastWhile { it.isDigit() || it == '.' }
                if (tailDigits.isNotEmpty() && expr.length > tailDigits.length) {
                    val prefix = expr.dropLast(tailDigits.length)
                    if (prefix.endsWith("(−")) {
                        prefix.dropLast(2) + tailDigits
                    } else {
                        "$prefix(−$tailDigits)"
                    }
                } else {
                    "−($expr)"
                }
            }
            recomputePreview(
                current.copy(
                    expression = toggled,
                    finalResult = "",
                    errorType = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun deleteLast() {
        _uiState.update { current ->
            if (current.justEvaluated) {
                return@update CalculatorUiState(
                    lastAnswer = current.lastAnswer,
                    angleMode = current.angleMode
                )
            }
            val expr = current.expression
            if (expr.isEmpty()) return@update current

            val funcSuffixes = listOf(
                "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
                "sin(", "cos(", "tan(",
                "sqrt(", "cbrt(", "log(", "ln(",
                "√(", "∛("
            )
            val matchedSuffix = funcSuffixes.firstOrNull { expr.endsWith(it) }
            val nextExpr = if (matchedSuffix != null) {
                expr.dropLast(matchedSuffix.length)
            } else {
                expr.dropLast(1)
            }
            recomputePreview(
                current.copy(
                    expression = nextExpr,
                    finalResult = "",
                    errorType = null
                )
            )
        }
    }

    fun clearAll() {
        _uiState.update {
            CalculatorUiState(
                lastAnswer = it.lastAnswer,
                angleMode = it.angleMode
            )
        }
    }

    fun injectValue(value: String) {
        if (value.isBlank()) return
        val normalized = value.replace("-", "−")
        _uiState.update { current ->
            recomputePreview(
                current.copy(
                    expression = normalized,
                    finalResult = "",
                    errorType = null,
                    justEvaluated = false
                )
            )
        }
    }

    fun evaluate() {
        val current = _uiState.value
        val raw = current.expression.trim()
        if (raw.isEmpty()) return

        // Auto-close open parentheses if user forgot trailing ')'
        val openCount = raw.count { it == '(' }
        val closeCount = raw.count { it == ')' }
        val balanced = if (openCount > closeCount) {
            raw + ")".repeat(openCount - closeCount)
        } else {
            raw
        }

        when (val res = MathEvaluator.evaluate(balanced, current.angleMode)) {
            is EvaluationResult.Success -> {
                _uiState.update {
                    it.copy(
                        expression = balanced,
                        finalResult = res.formatted,
                        previewResult = res.formatted,
                        lastAnswer = res.formatted,
                        errorType = null,
                        justEvaluated = true
                    )
                }
                viewModelScope.launch {
                    historyRepository.saveCalculation(
                        toolType = toolType,
                        expression = balanced,
                        result = res.formatted
                    )
                }
            }
            is EvaluationResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorType = res.type,
                        finalResult = "",
                        justEvaluated = false
                    )
                }
            }
        }
    }

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(previewResult = "")
        }
        val openCount = state.expression.count { it == '(' }
        val closeCount = state.expression.count { it == ')' }
        val balanced = if (openCount > closeCount) {
            state.expression + ")".repeat(openCount - closeCount)
        } else {
            state.expression
        }
        return when (val res = MathEvaluator.evaluate(balanced, state.angleMode)) {
            is EvaluationResult.Success -> state.copy(previewResult = res.formatted)
            is EvaluationResult.Error -> state.copy(previewResult = "")
        }
    }

    companion object {
        fun provideFactory(
            historyRepository: HistoryRepository,
            preferencesRepository: PreferencesRepository,
            toolType: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CalculatorViewModel(historyRepository, preferencesRepository, toolType) as T
            }
        }
    }
}
