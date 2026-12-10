package com.Caksata5.Xumfip.domain.usecase

import com.Caksata5.Xumfip.domain.model.StageOutcome

class EvaluateStageUseCase {

    fun stars(outcome: StageOutcome, movesLeft: Int): Int = when {
        outcome != StageOutcome.ORDERS_SERVED -> 0
        movesLeft >= 6 -> 3
        movesLeft >= 3 -> 2
        else -> 1
    }

    fun unlockedStages(clearedIndices: Set<Int>, totalStages: Int): Int {
        var next = 1
        while (next < totalStages && clearedIndices.contains(next)) {
            next += 1
        }
        return next
    }
}
