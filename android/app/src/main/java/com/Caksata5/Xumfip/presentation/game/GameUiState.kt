package com.Caksata5.Xumfip.presentation.game

import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.Candy
import com.Caksata5.Xumfip.domain.model.FiestaOrder
import com.Caksata5.Xumfip.domain.model.GameSettings

data class GameUiState(
    val stageIndex: Int = 1,
    val cols: Int = GameConfig.COLS,
    val rows: Int = GameConfig.ROWS,
    val board: List<Candy> = emptyList(),
    val selected: Int = -1,
    val hinted: Set<Int> = emptySet(),
    val clearing: Set<Int> = emptySet(),
    val moves: Int = GameConfig.MOVES_PER_STAGE,
    val strikes: Int = 0,
    val streak: Int = 0,
    val score: Int = 0,
    val secondsLeft: Int = GameConfig.CLOCK_SECONDS,
    val orders: List<FiestaOrder> = emptyList(),
    val ordersServed: Int = 0,
    val ordersGoal: Int = GameConfig.ORDERS_GOAL,
    val freeShuffles: Int = 0,
    val paused: Boolean = false,
    val busy: Boolean = false,
    val reshuffling: Boolean = false,
    val lastGain: Int = 0,
    val settings: GameSettings = GameSettings()
) {
    val streakMultiplier: Double
        get() = (1.0 + GameConfig.STREAK_STEP * streak).coerceAtMost(GameConfig.MAX_STREAK_MULTIPLIER)

    val shuffleEnabled: Boolean
        get() = !busy && !paused && (freeShuffles > 0 || moves > 1)
}
