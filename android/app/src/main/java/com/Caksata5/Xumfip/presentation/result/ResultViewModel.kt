package com.Caksata5.Xumfip.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class ResultUiState(
    val coins: Int = 0,
    val bestScore: Int = 0,
    val unlockedStages: Int = 1,
    val totalStages: Int = GameConfig.TOTAL_STAGES
)

class ResultViewModel(
    progressRepository: ProgressRepository,
    private val evaluateStage: EvaluateStageUseCase
) : ViewModel() {

    val state: StateFlow<ResultUiState> = progressRepository.progress
        .map { progress ->
            ResultUiState(
                coins = progress.coins,
                bestScore = progress.bestScore,
                unlockedStages = evaluateStage.unlockedStages(
                    progress.stageStars.keys,
                    GameConfig.TOTAL_STAGES
                ),
                totalStages = GameConfig.TOTAL_STAGES
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ResultUiState()
        )
}
