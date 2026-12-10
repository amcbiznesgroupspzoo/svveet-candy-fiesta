package com.Caksata5.Xumfip.presentation.levelmap

data class StageNode(
    val index: Int,
    val stars: Int,
    val unlocked: Boolean,
    val cleared: Boolean
)

data class LevelMapUiState(
    val nodes: List<StageNode> = emptyList(),
    val clearedStages: Int = 0,
    val totalStages: Int = 12
)
