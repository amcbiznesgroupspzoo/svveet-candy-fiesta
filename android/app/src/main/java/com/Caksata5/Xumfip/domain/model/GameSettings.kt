package com.Caksata5.Xumfip.domain.model

enum class SwapInput {
    TAP,
    DRAG
}

enum class MotionLevel {
    FULL,
    REDUCED
}

data class GameSettings(
    val swapInput: SwapInput = SwapInput.TAP,
    val motion: MotionLevel = MotionLevel.FULL,
    val idleHint: Boolean = true,
    val colourMarkers: Boolean = false
) {
    val reducedMotion: Boolean
        get() = motion == MotionLevel.REDUCED
}
