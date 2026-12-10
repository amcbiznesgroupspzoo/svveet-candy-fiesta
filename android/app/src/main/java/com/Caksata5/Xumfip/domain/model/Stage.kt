package com.Caksata5.Xumfip.domain.model

data class StageConfig(
    val index: Int,
    val orderSize: Int,
    val moves: Int,
    val clockSeconds: Int,
    val ordersGoal: Int
)

enum class StageOutcome {
    ORDERS_SERVED,
    OUT_OF_SWAPS,
    CANDY_SPILLED,
    MUSIC_STOPPED
}

data class StageResult(
    val stageIndex: Int,
    val outcome: StageOutcome,
    val score: Int,
    val ordersServed: Int,
    val bestCascade: Int,
    val bestStreak: Int,
    val movesLeft: Int,
    val stars: Int,
    val coins: Int,
    val newBest: Boolean,
    val completedMissions: List<MissionId>,
    val unlockedCards: List<CardId>
) {
    val won: Boolean
        get() = outcome == StageOutcome.ORDERS_SERVED
}
