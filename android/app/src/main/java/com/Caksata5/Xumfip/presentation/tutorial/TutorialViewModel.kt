package com.Caksata5.Xumfip.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class TutorialViewModel(
    progressRepository: ProgressRepository,
    private val evaluateStage: EvaluateStageUseCase
) : ViewModel() {

    val currentStage: StateFlow<Int> = progressRepository.progress
        .map { progress ->
            evaluateStage.unlockedStages(progress.stageStars.keys, GameConfig.TOTAL_STAGES)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = 1
        )
}
