package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HistoryEntity
import com.example.data.local.HistoryRepository
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.PreferencesRepository
import com.example.data.preferences.UserPreferences
import com.example.domain.math.AngleMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val latestHistory: StateFlow<HistoryEntity?> = historyRepository.latestHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val historyCount: StateFlow<Int> = historyRepository.historyCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    private val _pendingReusedResult = MutableStateFlow<String?>(null)
    val pendingReusedResult: StateFlow<String?> = _pendingReusedResult.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setAngleMode(mode: AngleMode) {
        viewModelScope.launch {
            preferencesRepository.setAngleMode(mode)
        }
    }

    fun queueReusedResult(value: String) {
        _pendingReusedResult.value = value
    }

    fun consumeReusedResult(): String? {
        val value = _pendingReusedResult.value
        _pendingReusedResult.value = null
        return value
    }

    companion object {
        fun provideFactory(
            preferencesRepository: PreferencesRepository,
            historyRepository: HistoryRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(preferencesRepository, historyRepository) as T
            }
        }
    }
}
