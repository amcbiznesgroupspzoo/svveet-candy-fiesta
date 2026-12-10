package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.domain.model.CardDefinition
import com.Caksata5.Xumfip.domain.model.CardId
import com.Caksata5.Xumfip.domain.model.CardSet
import com.Caksata5.Xumfip.domain.model.CollectionCard
import com.Caksata5.Xumfip.domain.model.PlayerProgress

class BuildCollectionUseCase(private val definitions: List<CardDefinition>) {

    operator fun invoke(progress: PlayerProgress): List<CollectionCard> =
        definitions.map { definition ->
            CollectionCard(
                id = definition.id,
                candyType = definition.candyType,
                goal = definition.goal,
                progress = progressOf(definition, progress)
            )
        }

    fun completedSets(cards: List<CollectionCard>): Int =
        CardSet.entries.count { set ->
            val group = cards.filter { it.id.set == set }
            group.isNotEmpty() && group.all { it.unlocked }
        }

    private fun progressOf(definition: CardDefinition, progress: PlayerProgress): Int {
        val type = definition.candyType
        if (type != null) {
            return progress.candyCleared[type] ?: 0
        }
        return when (definition.id) {
            CardId.DOUBLE_DROP -> progress.cascadeTwoPlus
            CardId.STRIPED_CHEW -> progress.stripedMade
            CardId.PINATA_STAR -> progress.pinataMade
            CardId.CASCADE_CROWN -> progress.bestCascade
            CardId.FIESTA_RIBBON -> progress.ordersServed
            else -> 0
        }
    }
}
