package com.Caksata5.Xumfip.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.data.sample.SampleData
import com.Caksata5.Xumfip.domain.model.PlayerProgress
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.BuildCollectionUseCase
import com.Caksata5.Xumfip.domain.usecase.BuildMissionsUseCase
import com.Caksata5.Xumfip.domain.usecase.EvaluateStageUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MenuViewModel(
    progressRepository: ProgressRepository,
    private val buildMissions: BuildMissionsUseCase,
    private val buildCollection: BuildCollectionUseCase,
    private val evaluateStage: EvaluateStageUseCase
) : ViewModel() {

    val state: StateFlow<MenuUiState> = progressRepository.progress
        .map { progress -> toUiState(progress) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = toUiState(progressRepository.progress.value)
        )

    private fun toUiState(progress: PlayerProgress): MenuUiState {
        val stageIndex = evaluateStage.unlockedStages(
            progress.stageStars.keys,
            GameConfig.TOTAL_STAGES
        )
        val missions = buildMissions(progress)
        val cards = buildCollection(progress)
        return MenuUiState(
            currentStage = stageIndex,
            orderSize = SampleData.stageAt(stageIndex).orderSize,
            coins = progress.coins,
            bestScore = progress.bestScore,
            totalStars = progress.totalStars,
            clearedStages = progress.clearedStages,
            totalStages = GameConfig.TOTAL_STAGES,
            missionsDone = missions.count { it.complete },
            totalMissions = GameConfig.TOTAL_MISSIONS,
            cardsUnlocked = cards.count { it.unlocked },
            totalCards = GameConfig.TOTAL_CARDS
        )
    }
}
