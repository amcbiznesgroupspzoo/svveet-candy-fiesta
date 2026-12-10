package com.Caksata5.Xumfip.presentation.missions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.Mission
import com.Caksata5.Xumfip.domain.model.MissionId
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.BuildMissionsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MissionsUiState(
    val missions: List<Mission> = emptyList(),
    val done: Int = 0,
    val total: Int = GameConfig.TOTAL_MISSIONS
)

class MissionsViewModel(
    private val progressRepository: ProgressRepository,
    private val buildMissions: BuildMissionsUseCase
) : ViewModel() {

    val state: StateFlow<MissionsUiState> = progressRepository.progress
        .map { progress ->
            val missions = buildMissions(progress)
            MissionsUiState(
                missions = missions,
                done = missions.count { it.complete },
                total = GameConfig.TOTAL_MISSIONS
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MissionsUiState()
        )

    fun claim(id: MissionId) {
        val current = buildMissions(progressRepository.progress.value)
            .firstOrNull { it.id == id } ?: return
        if (!current.complete || current.claimed) {
            return
        }
        progressRepository.update { stored ->
            stored.copy(
                coins = stored.coins + current.reward,
                claimedMissions = stored.claimedMissions + id
            )
        }
    }
}
