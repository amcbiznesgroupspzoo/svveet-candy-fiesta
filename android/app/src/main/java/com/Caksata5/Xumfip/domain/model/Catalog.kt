package com.Caksata5.Xumfip.domain.model

data class MissionDefinition(
    val id: MissionId,
    val goal: Int,
    val reward: Int
)

data class CardDefinition(
    val id: CardId,
    val candyType: CandyType?,
    val goal: Int
)
