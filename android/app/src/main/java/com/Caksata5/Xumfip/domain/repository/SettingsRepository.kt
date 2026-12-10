package com.Caksata5.Xumfip.domain.repository

import com.Caksata5.Xumfip.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>
    fun update(transform: (GameSettings) -> GameSettings)
}
