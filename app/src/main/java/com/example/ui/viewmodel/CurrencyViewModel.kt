package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryRepository
import com.example.data.repository.CurrencyFetchResult
import com.example.data.repository.CurrencyRepository
import com.example.data.repository.LiveExchangeRates
import com.example.data.repository.SupportedCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

sealed interface CurrencyNetworkState {
    data object Loading : CurrencyNetworkState
    data class Live(val rates: LiveExchangeRates) : CurrencyNetworkState
    data class Offline(val errorMessage: String) : CurrencyNetworkState
}

data class CurrencyUiState(
    val amountInput: String = "100",
    val fromCurrency: SupportedCurrency = SupportedCurrency.USD,
    val toCurrency: SupportedCurrency = SupportedCurrency.INR,
    val networkState: CurrencyNetworkState = CurrencyNetworkState.Loading,
    val convertedAmount: String = "",
    val unitRateDisplay: String = ""
)

class CurrencyViewModel(
    private val currencyRepository: CurrencyRepository,
    private val historyRepository: HistoryRepository,
    autoLoad: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(CurrencyUiState())
    val uiState: StateFlow<CurrencyUiState> = _uiState.asStateFlow()

    init {
        if (autoLoad) {
            refreshRates()
        }
    }

    fun updateAmount(input: String) {
        _uiState.update { state ->
            recomputeConversion(state.copy(amountInput = input))
        }
    }

    fun selectFromCurrency(currency: SupportedCurrency) {
        if (currency == _uiState.value.fromCurrency) return
        _uiState.update { it.copy(fromCurrency = currency) }
        refreshRates()
    }

    fun selectToCurrency(currency: SupportedCurrency) {
        _uiState.update { state ->
            recomputeConversion(state.copy(toCurrency = currency))
        }
    }

    fun swapCurrencies() {
        val current = _uiState.value
        _uiState.update {
            it.copy(
                fromCurrency = current.toCurrency,
                toCurrency = current.fromCurrency
            )
        }
        refreshRates()
    }

    fun refreshRates() {
        val base = _uiState.value.fromCurrency
        _uiState.update {
            it.copy(
                networkState = CurrencyNetworkState.Loading,
                convertedAmount = "",
                unitRateDisplay = ""
            )
        }
        viewModelScope.launch {
            when (val result = currencyRepository.fetchLiveRates(base)) {
                is CurrencyFetchResult.Success -> {
                    _uiState.update { state ->
                        recomputeConversion(
                            state.copy(networkState = CurrencyNetworkState.Live(result.data))
                        )
                    }
                }
                is CurrencyFetchResult.NetworkError -> {
                    _uiState.update {
                        it.copy(
                            networkState = CurrencyNetworkState.Offline(result.message),
                            convertedAmount = "",
                            unitRateDisplay = ""
                        )
                    }
                }
            }
        }
    }

    fun saveToHistory() {
        val current = _uiState.value
        if (current.networkState !is CurrencyNetworkState.Live || current.convertedAmount.isBlank()) {
            return
        }
        val expression = "${current.amountInput} ${current.fromCurrency.code} → ${current.toCurrency.code}"
        val result = "${current.convertedAmount} ${current.toCurrency.code}"
        viewModelScope.launch {
            historyRepository.saveCalculation(
                toolType = "Currency",
                expression = expression,
                result = result
            )
        }
    }

    private fun recomputeConversion(state: CurrencyUiState): CurrencyUiState {
        val live = (state.networkState as? CurrencyNetworkState.Live)?.rates ?: return state.copy(
            convertedAmount = "",
            unitRateDisplay = ""
        )
        val rate = if (state.fromCurrency == state.toCurrency) {
            1.0
        } else {
            live.rates[state.toCurrency.code]
        } ?: return state.copy(convertedAmount = "", unitRateDisplay = "")

        val rateFormatted = BigDecimal.valueOf(rate)
            .setScale(4, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

        val amountBd = state.amountInput.trim().toBigDecimalOrNull()
        val converted = if (amountBd != null && amountBd >= BigDecimal.ZERO) {
            amountBd.multiply(BigDecimal.valueOf(rate))
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString()
        } else {
            ""
        }
        return state.copy(
            convertedAmount = converted,
            unitRateDisplay = rateFormatted
        )
    }

    companion object {
        fun provideFactory(
            currencyRepository: CurrencyRepository,
            historyRepository: HistoryRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CurrencyViewModel(currencyRepository, historyRepository) as T
            }
        }
    }
}
