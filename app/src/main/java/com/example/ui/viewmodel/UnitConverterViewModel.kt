package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryRepository
import com.example.domain.converter.MeasureUnit
import com.example.domain.converter.UnitCategory
import com.example.domain.converter.UnitConverter
import com.example.domain.math.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UnitConverterUiState(
    val selectedCategory: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: MeasureUnit = MeasureUnit.METER,
    val toUnit: MeasureUnit = MeasureUnit.KILOMETER,
    val inputValue: String = "1000",
    val convertedResult: String = "1"
)

class UnitConverterViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnitConverterUiState())
    val uiState: StateFlow<UnitConverterUiState> = _uiState.asStateFlow()

    fun selectCategory(category: UnitCategory) {
        val units = MeasureUnit.unitsForCategory(category)
        val from = units.first()
        val to = units.getOrElse(1) { units.first() }
        _uiState.update { state ->
            recalculate(
                state.copy(
                    selectedCategory = category,
                    fromUnit = from,
                    toUnit = to
                )
            )
        }
    }

    fun selectFromUnit(unit: MeasureUnit) {
        _uiState.update { recalculate(it.copy(fromUnit = unit)) }
    }

    fun selectToUnit(unit: MeasureUnit) {
        _uiState.update { recalculate(it.copy(toUnit = unit)) }
    }

    fun swapUnits() {
        _uiState.update { state ->
            recalculate(state.copy(fromUnit = state.toUnit, toUnit = state.fromUnit))
        }
    }

    fun updateInput(input: String) {
        _uiState.update { recalculate(it.copy(inputValue = input)) }
    }

    fun saveToHistory() {
        val current = _uiState.value
        if (current.inputValue.isBlank() || current.convertedResult.isBlank()) return
        val expression = "${current.inputValue} ${current.fromUnit.symbol} → ${current.toUnit.symbol}"
        val result = "${current.convertedResult} ${current.toUnit.symbol}"
        viewModelScope.launch {
            historyRepository.saveCalculation(
                toolType = "Unit",
                expression = expression,
                result = result
            )
        }
    }

    private fun recalculate(state: UnitConverterUiState): UnitConverterUiState {
        val number = state.inputValue.trim().toDoubleOrNull()
        val formatted = if (number != null) {
            val converted = UnitConverter.convert(number, state.fromUnit, state.toUnit)
            MathEvaluator.formatNumber(converted)
        } else {
            ""
        }
        return state.copy(convertedResult = formatted)
    }

    companion object {
        fun provideFactory(historyRepository: HistoryRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return UnitConverterViewModel(historyRepository) as T
                }
            }
    }
}
