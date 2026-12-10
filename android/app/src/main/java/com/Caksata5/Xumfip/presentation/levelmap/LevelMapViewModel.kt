package com.Caksata5.Xumfip.presentation.levelmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.data.sample.SampleData
import com.Caksata5.Xumfip.domain.model.PlayerProgress
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LevelMapViewModel(
    progressRepository: ProgressRepository,
    private val evaluateStage: EvaluateStageUseCase
) : ViewModel() {

    val state: StateFlow<LevelMapUiState> = progressRepository.progress
        .map { progress -> toUiState(progress) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(progressRepository.progress.value)
        )

    private fun toUiState(progress: PlayerProgress): LevelMapUiState {
        val highest = evaluateStage.unlockedStages(progress.stageStars.keys, GameConfig.TOTAL_STAGES)
        val nodes = SampleData.stages.map { stage ->
            val stars = progress.stageStars[stage.index] ?: 0
            StageNode(
                index = stage.index,
                stars = stars,
                unlocked = stage.index <= highest,
                cleared = progress.stageStars.containsKey(stage.index)
            )
        }
        return LevelMapUiState(
            nodes = nodes,
            clearedStages = progress.clearedStages,
            totalStages = GameConfig.TOTAL_STAGES
        )
    }
}
