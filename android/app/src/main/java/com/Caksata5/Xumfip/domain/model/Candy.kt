package com.Caksata5.Xumfip.domain.model

enum class CandyType {
    STRAWBERRY,
    LEMON,
    MINT,
    BLUEBERRY,
    ORCHID
}

enum class CandyKind {
    NORMAL,
    STRIPED,
    PINATA
}

data class Candy(
    val type: CandyType,
    val kind: CandyKind,
    val id: Long
)

class CandyIdSource(private var value: Long = 1L) {
    fun next(): Long {
        val current = value
        value = current + 1L
        return current
    }
}
