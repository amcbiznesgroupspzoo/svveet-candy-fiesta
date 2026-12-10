package com.Caksata5.Xumfip.core.navigation

import com.Caksata5.Xumfip.domain.model.StageResult

sealed interface Screen {
    data object Splash : Screen
    data object Menu : Screen
    data object Tutorial : Screen
    data object LevelMap : Screen
    data object Collection : Screen
    data object Missions : Screen
    data object Settings : Screen
    data class Game(val stageIndex: Int, val attempt: Int) : Screen
    data class GameOver(val result: StageResult) : Screen
}
