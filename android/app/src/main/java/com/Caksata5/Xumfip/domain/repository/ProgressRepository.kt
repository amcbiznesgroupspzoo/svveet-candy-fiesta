package com.Caksata5.Xumfip.domain.repository

import com.Caksata5.Xumfip.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>
    fun update(transform: (PlayerProgress) -> PlayerProgress)
    fun reset()
}
