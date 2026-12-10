package com.Caksata5.Xumfip.data.repository

import com.Caksata5.Xumfip.data.local.FiestaPreferences
import com.Caksata5.Xumfip.domain.model.GameSettings
import com.Caksata5.Xumfip.domain.model.MotionLevel
import com.Caksata5.Xumfip.domain.model.SwapInput
import com.Caksata5.Xumfip.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val preferences: FiestaPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(load())

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun update(transform: (GameSettings) -> GameSettings) {
        val next = transform(state.value)
        state.value = next
        persist(next)
    }

    private fun load(): GameSettings {
        val swapRaw = preferences.readString(FiestaPreferences.KEY_SWAP_INPUT, SwapInput.TAP.name)
        val motionRaw = preferences.readString(FiestaPreferences.KEY_MOTION, MotionLevel.FULL.name)
        return GameSettings(
            swapInput = SwapInput.entries.firstOrNull { it.name == swapRaw } ?: SwapInput.TAP,
            motion = MotionLevel.entries.firstOrNull { it.name == motionRaw } ?: MotionLevel.FULL,
            idleHint = preferences.readBoolean(FiestaPreferences.KEY_IDLE_HINT, true),
            colourMarkers = preferences.readBoolean(FiestaPreferences.KEY_COLOUR_MARKERS, false)
        )
    }

    private fun persist(value: GameSettings) {
        preferences.writeString(FiestaPreferences.KEY_SWAP_INPUT, value.swapInput.name)
        preferences.writeString(FiestaPreferences.KEY_MOTION, value.motion.name)
        preferences.writeBoolean(FiestaPreferences.KEY_IDLE_HINT, value.idleHint)
        preferences.writeBoolean(FiestaPreferences.KEY_COLOUR_MARKERS, value.colourMarkers)
    }
}
