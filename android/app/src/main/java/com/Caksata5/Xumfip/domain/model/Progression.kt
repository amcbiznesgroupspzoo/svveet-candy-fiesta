package com.Caksata5.Xumfip.domain.model

enum class MissionId {
    SWEET_START,
    CHAIN_REACTION,
    ORDER_UP,
    CLEAN_SWEEP,
    PARTY_TRICK,
    STREAK_MASTER
}

enum class CardSet {
    COLOURS,
    SPECIALS,
    MASTERY
}

enum class CardId(val set: CardSet) {
    STRAWBERRY_DROP(CardSet.COLOURS),
    LEMON_CHEW(CardSet.COLOURS),
    MINT_JELLY(CardSet.COLOURS),
    BLUEBERRY_GUM(CardSet.COLOURS),
    ORCHID_LOLLY(CardSet.COLOURS),
    DOUBLE_DROP(CardSet.SPECIALS),
    STRIPED_CHEW(CardSet.SPECIALS),
    PINATA_STAR(CardSet.SPECIALS),
    CASCADE_CROWN(CardSet.MASTERY),
    FIESTA_RIBBON(CardSet.MASTERY)
}

data class Mission(
    val id: MissionId,
    val goal: Int,
    val reward: Int,
    val progress: Int,
    val claimed: Boolean
) {
    val complete: Boolean
        get() = progress >= goal

    val ratio: Float
        get() = if (goal <= 0) 0f else (progress.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
}

data class CollectionCard(
    val id: CardId,
    val candyType: CandyType?,
    val goal: Int,
    val progress: Int
) {
    val unlocked: Boolean
        get() = progress >= goal

    val ratio: Float
        get() = if (goal <= 0) 0f else (progress.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
}

data class PlayerProgress(
    val bestScore: Int = 0,
    val coins: Int = 0,
    val stageStars: Map<Int, Int> = emptyMap(),
    val candyCleared: Map<CandyType, Int> = emptyMap(),
    val ordersServed: Int = 0,
    val cascadeTwoPlus: Int = 0,
    val stripedMade: Int = 0,
    val pinataMade: Int = 0,
    val bestCascade: Int = 0,
    val bestStreak: Int = 0,
    val cleanSweeps: Int = 0,
    val claimedMissions: Set<MissionId> = emptySet()
) {
    val totalStars: Int
        get() = stageStars.values.sum()

    val clearedStages: Int
        get() = stageStars.size

    val totalCandyCleared: Int
        get() = candyCleared.values.sum()
}
