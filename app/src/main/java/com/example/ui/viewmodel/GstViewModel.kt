package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryRepository
import com.example.domain.calculator.GstCalculator
import com.example.domain.calculator.GstMode
import com.example.domain.calculator.GstResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class GstUiState(
    val amountInput: String = "1000",
    val selectedRate: Int = 18,
    val mode: GstMode = GstMode.ADD_GST,
    val result: GstResult? = GstCalculator.calculate(BigDecimal("1000"), 18, GstMode.ADD_GST),
    val isInvalidInput: Boolean = false
)

class GstViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GstUiState())
    val uiState: StateFlow<GstUiState> = _uiState.asStateFlow()

    fun updateAmount(input: String) {
        _uiState.update { state ->
            recalculate(state.copy(amountInput = input))
        }
    }

    fun selectRate(rate: Int) {
        _uiState.update { state ->
            recalculate(state.copy(selectedRate = rate))
        }
    }

    fun selectMode(mode: GstMode) {
        _uiState.update { state ->
            recalculate(state.copy(mode = mode))
        }
    }

    fun saveToHistory() {
        val current = _uiState.value
        val res = current.result ?: return
        val modeLabel = if (current.mode == GstMode.ADD_GST) "+GST" else "-GST"
        val expression = "${current.amountInput} ($modeLabel ${res.ratePercent}%)"
        val resultText = "${res.finalAmount.toPlainString()} (GST: ${res.gstAmount.toPlainString()})"
        viewModelScope.launch {
            historyRepository.saveCalculation(
                toolType = "GST",
                expression = expression,
                result = resultText
            )
        }
    }

    private fun recalculate(state: GstUiState): GstUiState {
        val trimmed = state.amountInput.trim()
        if (trimmed.isEmpty()) {
            return state.copy(result = null, isInvalidInput = false)
        }
        val bd = trimmed.toBigDecimalOrNull()
        val calc = if (bd != null && bd >= BigDecimal.ZERO) {
            GstCalculator.calculate(bd, state.selectedRate, state.mode)
        } else {
            null
        }
        return state.copy(
            result = calc,
            isInvalidInput = calc == null
        )
    }

    companion object {
        fun provideFactory(historyRepository: HistoryRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GstViewModel(historyRepository) as T
                }
            }
    }
}
