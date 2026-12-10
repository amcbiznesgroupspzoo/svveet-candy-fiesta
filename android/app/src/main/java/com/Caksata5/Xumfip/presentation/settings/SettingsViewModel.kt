package com.Caksata5.Xumfip.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.domain.model.GameSettings
import com.Caksata5.Xumfip.domain.model.MotionLevel
import com.Caksata5.Xumfip.domain.model.SwapInput
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    val state: StateFlow<GameSettings> = settingsRepository.settings
        .map { value -> value }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = settingsRepository.settings.value
        )

    fun setSwapInput(value: SwapInput) {
        settingsRepository.update { current -> current.copy(swapInput = value) }
    }

    fun setMotion(value: MotionLevel) {
        settingsRepository.update { current -> current.copy(motion = value) }
    }

    fun setIdleHint(value: Boolean) {
        settingsRepository.update { current -> current.copy(idleHint = value) }
    }

    fun setColourMarkers(value: Boolean) {
        settingsRepository.update { current -> current.copy(colourMarkers = value) }
    }

    fun resetProgress() {
        progressRepository.reset()
    }
}
