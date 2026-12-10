package com.Caksata5.Xumfip.presentation.collection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.CollectionCard
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import com.Caksata5.Xumfip.domain.usecase.BuildCollectionUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CollectionUiState(
    val cards: List<CollectionCard> = emptyList(),
    val unlocked: Int = 0,
    val totalCards: Int = GameConfig.TOTAL_CARDS,
    val completedSets: Int = 0,
    val totalSets: Int = GameConfig.TOTAL_SETS
)

class CollectionViewModel(
    progressRepository: ProgressRepository,
    private val buildCollection: BuildCollectionUseCase
) : ViewModel() {

    val state: StateFlow<CollectionUiState> = progressRepository.progress
        .map { progress ->
            val cards = buildCollection(progress)
            CollectionUiState(
                cards = cards,
                unlocked = cards.count { it.unlocked },
                totalCards = GameConfig.TOTAL_CARDS,
                completedSets = buildCollection.completedSets(cards),
                totalSets = GameConfig.TOTAL_SETS
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CollectionUiState()
        )
}
