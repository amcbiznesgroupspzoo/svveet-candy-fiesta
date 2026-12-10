package com.Caksata5.Xumfip.data.sample

import com.Caksata5.Xumfip.core.config.GameConfig
import com.Caksata5.Xumfip.domain.model.CandyType
import com.Caksata5.Xumfip.domain.model.CardDefinition
import com.Caksata5.Xumfip.domain.model.CardId
import com.Caksata5.Xumfip.domain.model.MissionDefinition
import com.Caksata5.Xumfip.domain.model.MissionId
import com.Caksata5.Xumfip.domain.model.StageConfig

object SampleData {

    val stages: List<StageConfig> = (1..GameConfig.TOTAL_STAGES).map { index ->
        StageConfig(
            index = index,
            orderSize = (8 + 2 * index).coerceIn(8, 30),
            moves = GameConfig.MOVES_PER_STAGE,
            clockSeconds = GameConfig.CLOCK_SECONDS,
            ordersGoal = GameConfig.ORDERS_GOAL
        )
    }

    val missionDefinitions: List<MissionDefinition> = listOf(
        MissionDefinition(MissionId.SWEET_START, goal = 120, reward = 150),
        MissionDefinition(MissionId.CHAIN_REACTION, goal = 4, reward = 200),
        MissionDefinition(MissionId.ORDER_UP, goal = 12, reward = 250),
        MissionDefinition(MissionId.CLEAN_SWEEP, goal = 1, reward = 200),
        MissionDefinition(MissionId.PARTY_TRICK, goal = 4, reward = 300),
        MissionDefinition(MissionId.STREAK_MASTER, goal = 5, reward = 350)
    )

    val cardDefinitions: List<CardDefinition> = listOf(
        CardDefinition(CardId.STRAWBERRY_DROP, CandyType.STRAWBERRY, goal = 40),
        CardDefinition(CardId.LEMON_CHEW, CandyType.LEMON, goal = 60),
        CardDefinition(CardId.MINT_JELLY, CandyType.MINT, goal = 80),
        CardDefinition(CardId.BLUEBERRY_GUM, CandyType.BLUEBERRY, goal = 100),
        CardDefinition(CardId.ORCHID_LOLLY, CandyType.ORCHID, goal = 120),
        CardDefinition(CardId.DOUBLE_DROP, null, goal = 10),
        CardDefinition(CardId.STRIPED_CHEW, null, goal = 5),
        CardDefinition(CardId.PINATA_STAR, null, goal = 3),
        CardDefinition(CardId.CASCADE_CROWN, null, goal = 5),
        CardDefinition(CardId.FIESTA_RIBBON, null, goal = 30)
    )

    fun stageAt(index: Int): StageConfig =
        stages.firstOrNull { it.index == index } ?: stages.first()
}
