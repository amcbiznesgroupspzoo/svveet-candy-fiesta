package com.Caksata5.Xumfip.domain.model

data class FiestaOrder(
    val id: Long,
    val type: CandyType,
    val target: Int,
    val collected: Int
) {
    val complete: Boolean
        get() = collected >= target

    val progress: Float
        get() = if (target <= 0) 0f else (collected.toFloat() / target.toFloat()).coerceIn(0f, 1f)
}
