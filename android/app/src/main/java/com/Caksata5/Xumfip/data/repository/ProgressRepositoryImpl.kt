package com.Caksata5.Xumfip.data.repository

import com.Caksata5.Xumfip.data.local.FiestaPreferences
import com.Caksata5.Xumfip.domain.model.CandyType
import com.Caksata5.Xumfip.domain.model.MissionId
import com.Caksata5.Xumfip.domain.model.PlayerProgress
import com.Caksata5.Xumfip.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val preferences: FiestaPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(load())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun update(transform: (PlayerProgress) -> PlayerProgress) {
        val next = transform(state.value)
        state.value = next
        persist(next)
    }

    override fun reset() {
        preferences.clearProgress(
            listOf(
                FiestaPreferences.KEY_BEST_SCORE,
                FiestaPreferences.KEY_COINS,
                FiestaPreferences.KEY_STAGE_STARS,
                FiestaPreferences.KEY_CANDY_CLEARED,
                FiestaPreferences.KEY_ORDERS_SERVED,
                FiestaPreferences.KEY_CASCADE_TWO_PLUS,
                FiestaPreferences.KEY_STRIPED_MADE,
                FiestaPreferences.KEY_PINATA_MADE,
                FiestaPreferences.KEY_BEST_CASCADE,
                FiestaPreferences.KEY_BEST_STREAK,
                FiestaPreferences.KEY_CLEAN_SWEEPS,
                FiestaPreferences.KEY_CLAIMED_MISSIONS
            )
        )
        state.value = PlayerProgress()
    }

    private fun load(): PlayerProgress = PlayerProgress(
        bestScore = preferences.readInt(FiestaPreferences.KEY_BEST_SCORE, 0),
        coins = preferences.readInt(FiestaPreferences.KEY_COINS, 0),
        stageStars = decodeIntMap(preferences.readString(FiestaPreferences.KEY_STAGE_STARS, "")),
        candyCleared = decodeCandyMap(preferences.readString(FiestaPreferences.KEY_CANDY_CLEARED, "")),
        ordersServed = preferences.readInt(FiestaPreferences.KEY_ORDERS_SERVED, 0),
        cascadeTwoPlus = preferences.readInt(FiestaPreferences.KEY_CASCADE_TWO_PLUS, 0),
        stripedMade = preferences.readInt(FiestaPreferences.KEY_STRIPED_MADE, 0),
        pinataMade = preferences.readInt(FiestaPreferences.KEY_PINATA_MADE, 0),
        bestCascade = preferences.readInt(FiestaPreferences.KEY_BEST_CASCADE, 0),
        bestStreak = preferences.readInt(FiestaPreferences.KEY_BEST_STREAK, 0),
        cleanSweeps = preferences.readInt(FiestaPreferences.KEY_CLEAN_SWEEPS, 0),
        claimedMissions = decodeMissions(preferences.readString(FiestaPreferences.KEY_CLAIMED_MISSIONS, ""))
    )

    private fun persist(value: PlayerProgress) {
        preferences.writeInt(FiestaPreferences.KEY_BEST_SCORE, value.bestScore)
        preferences.writeInt(FiestaPreferences.KEY_COINS, value.coins)
        preferences.writeString(FiestaPreferences.KEY_STAGE_STARS, encodeIntMap(value.stageStars))
        preferences.writeString(FiestaPreferences.KEY_CANDY_CLEARED, encodeCandyMap(value.candyCleared))
        preferences.writeInt(FiestaPreferences.KEY_ORDERS_SERVED, value.ordersServed)
        preferences.writeInt(FiestaPreferences.KEY_CASCADE_TWO_PLUS, value.cascadeTwoPlus)
        preferences.writeInt(FiestaPreferences.KEY_STRIPED_MADE, value.stripedMade)
        preferences.writeInt(FiestaPreferences.KEY_PINATA_MADE, value.pinataMade)
        preferences.writeInt(FiestaPreferences.KEY_BEST_CASCADE, value.bestCascade)
        preferences.writeInt(FiestaPreferences.KEY_BEST_STREAK, value.bestStreak)
        preferences.writeInt(FiestaPreferences.KEY_CLEAN_SWEEPS, value.cleanSweeps)
        preferences.writeString(FiestaPreferences.KEY_CLAIMED_MISSIONS, encodeMissions(value.claimedMissions))
    }

    private fun encodeIntMap(source: Map<Int, Int>): String =
        source.entries.joinToString(separator = ";") { entry -> entry.key.toString() + "=" + entry.value }

    private fun decodeIntMap(raw: String): Map<Int, Int> {
        if (raw.isBlank()) {
            return emptyMap()
        }
        val result = LinkedHashMap<Int, Int>()
        for (chunk in raw.split(";")) {
            val parts = chunk.split("=")
            if (parts.size == 2) {
                val key = parts[0].toIntOrNull()
                val value = parts[1].toIntOrNull()
                if (key != null && value != null) {
                    result[key] = value
                }
            }
        }
        return result
    }

    private fun encodeCandyMap(source: Map<CandyType, Int>): String =
        source.entries.joinToString(separator = ";") { entry -> entry.key.name + "=" + entry.value }

    private fun decodeCandyMap(raw: String): Map<CandyType, Int> {
        if (raw.isBlank()) {
            return emptyMap()
        }
        val result = LinkedHashMap<CandyType, Int>()
        for (chunk in raw.split(";")) {
            val parts = chunk.split("=")
            if (parts.size == 2) {
                val key = CandyType.entries.firstOrNull { it.name == parts[0] }
                val value = parts[1].toIntOrNull()
                if (key != null && value != null) {
                    result[key] = value
                }
            }
        }
        return result
    }

    private fun encodeMissions(source: Set<MissionId>): String =
        source.joinToString(separator = ";") { it.name }

    private fun decodeMissions(raw: String): Set<MissionId> {
        if (raw.isBlank()) {
            return emptySet()
        }
        val result = LinkedHashSet<MissionId>()
        for (chunk in raw.split(";")) {
            val value = MissionId.entries.firstOrNull { it.name == chunk }
            if (value != null) {
                result.add(value)
            }
        }
        return result
    }
}
