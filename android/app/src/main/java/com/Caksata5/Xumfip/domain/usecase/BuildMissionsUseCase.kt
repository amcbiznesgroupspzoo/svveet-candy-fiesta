package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.domain.model.Mission
import com.Caksata5.Xumfip.domain.model.MissionDefinition
import com.Caksata5.Xumfip.domain.model.MissionId
import com.Caksata5.Xumfip.domain.model.PlayerProgress

class BuildMissionsUseCase(private val definitions: List<MissionDefinition>) {

    operator fun invoke(progress: PlayerProgress): List<Mission> =
        definitions.map { definition ->
            Mission(
                id = definition.id,
                goal = definition.goal,
                reward = definition.reward,
                progress = progressOf(definition.id, progress),
                claimed = progress.claimedMissions.contains(definition.id)
            )
        }

    private fun progressOf(id: MissionId, progress: PlayerProgress): Int = when (id) {
        MissionId.SWEET_START -> progress.totalCandyCleared
        MissionId.CHAIN_REACTION -> progress.bestCascade
        MissionId.ORDER_UP -> progress.ordersServed
        MissionId.CLEAN_SWEEP -> progress.cleanSweeps
        MissionId.PARTY_TRICK -> progress.pinataMade
        MissionId.STREAK_MASTER -> progress.bestStreak
    }
}
