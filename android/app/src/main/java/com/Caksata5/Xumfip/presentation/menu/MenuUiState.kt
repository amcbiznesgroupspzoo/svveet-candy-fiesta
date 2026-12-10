package com.Caksata5.Xumfip.presentation.menu

data class MenuUiState(
    val currentStage: Int = 1,
    val orderSize: Int = 10,
    val coins: Int = 0,
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val clearedStages: Int = 0,
    val totalStages: Int = 12,
    val missionsDone: Int = 0,
    val totalMissions: Int = 6,
    val cardsUnlocked: Int = 0,
    val totalCards: Int = 10
)
