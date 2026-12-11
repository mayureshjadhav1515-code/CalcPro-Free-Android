package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryRepository
import com.example.domain.calculator.DiscountCalculator
import com.example.domain.calculator.DiscountResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal

data class DiscountUiState(
    val originalPriceInput: String = "1000",
    val firstDiscountInput: String = "20",
    val secondDiscountInput: String = "",
    val hasExtraDiscount: Boolean = false,
    val result: DiscountResult? = DiscountCalculator.calculate(
        BigDecimal("1000"),
        BigDecimal("20")
    ),
    val isInvalidInput: Boolean = false
)

class DiscountViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DiscountUiState())
    val uiState: StateFlow<DiscountUiState> = _uiState.asStateFlow()

    fun updateOriginalPrice(input: String) {
        _uiState.update { recalculate(it.copy(originalPriceInput = input)) }
    }

    fun updateFirstDiscount(input: String) {
        _uiState.update { recalculate(it.copy(firstDiscountInput = input)) }
    }

    fun updateSecondDiscount(input: String) {
        _uiState.update { recalculate(it.copy(secondDiscountInput = input)) }
    }

    fun toggleExtraDiscount(enabled: Boolean) {
        _uiState.update { state ->
            recalculate(
                state.copy(
                    hasExtraDiscount = enabled,
                    secondDiscountInput = if (enabled) state.secondDiscountInput else ""
                )
            )
        }
    }

    fun saveToHistory() {
        val current = _uiState.value
        val res = current.result ?: return
        val extra = if (current.hasExtraDiscount && current.secondDiscountInput.isNotBlank()) {
            " + ${current.secondDiscountInput}%"
        } else {
            ""
        }
        val expression = "${current.originalPriceInput} - ${current.firstDiscountInput}%$extra"
        viewModelScope.launch {
            historyRepository.saveCalculation(
                toolType = "Discount",
                expression = expression,
                result = res.finalPrice.toPlainString()
            )
        }
    }

    private fun recalculate(state: DiscountUiState): DiscountUiState {
        val priceText = state.originalPriceInput.trim()
        val d1Text = state.firstDiscountInput.trim()
        val d2Text = state.secondDiscountInput.trim()

        if (priceText.isEmpty() || d1Text.isEmpty()) {
            return state.copy(result = null, isInvalidInput = false)
        }

        val price = priceText.toBigDecimalOrNull()
        val d1 = d1Text.toBigDecimalOrNull()
        val d2 = if (!state.hasExtraDiscount || d2Text.isEmpty()) {
            BigDecimal.ZERO
        } else {
            d2Text.toBigDecimalOrNull()
        }

        val calc = if (price != null && d1 != null && d2 != null) {
            DiscountCalculator.calculate(price, d1, d2)
        } else {
            null
        }
        return state.copy(result = calc, isInvalidInput = calc == null)
    }

    companion object {
        fun provideFactory(historyRepository: HistoryRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DiscountViewModel(historyRepository) as T
                }
            }
    }
}
