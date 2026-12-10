package com.Caksata5.Xumfip.core.ui

import androidx.compose.ui.graphics.Color
import com.Caksata5.Xumfip.R
import com.Caksata5.Xumfip.core.theme.CandyBlueberry
import com.Caksata5.Xumfip.core.theme.CandyLemon
import com.Caksata5.Xumfip.core.theme.CandyMint
import com.Caksata5.Xumfip.core.theme.CandyOrchid
import com.Caksata5.Xumfip.core.theme.CandyStrawberry
import com.Caksata5.Xumfip.domain.model.CandyType

fun formatCount(value: Int): String {
    val digits = value.toString()
    if (digits.length <= 3) {
        return digits
    }
    val builder = StringBuilder()
    var taken = 0
    for (position in digits.length - 1 downTo 0) {
        builder.append(digits[position])
        taken += 1
        if (taken % 3 == 0 && position > 0) {
            builder.append(',')
        }
    }
    return builder.reverse().toString()
}

fun formatClock(totalSeconds: Int): String {
    val safe = if (totalSeconds < 0) 0 else totalSeconds
    val minutes = safe / 60
    val seconds = safe % 60
    val secondsText = if (seconds < 10) "0" + seconds else seconds.toString()
    return minutes.toString() + ":" + secondsText
}

fun formatMultiplier(value: Double): String {
    val scaled = (value * 10.0).toInt()
    return (scaled / 10).toString() + "." + (scaled % 10).toString()
}

fun candyDrawable(type: CandyType): Int = when (type) {
    CandyType.STRAWBERRY -> R.drawable.sprite_1
    CandyType.LEMON -> R.drawable.sprite_2
    CandyType.MINT -> R.drawable.sprite_3
    CandyType.BLUEBERRY -> R.drawable.sprite_4
    CandyType.ORCHID -> R.drawable.sprite_5
}

fun candyNameRes(type: CandyType): Int = when (type) {
    CandyType.STRAWBERRY -> R.string.candy_strawberry
    CandyType.LEMON -> R.string.candy_lemon
    CandyType.MINT -> R.string.candy_mint
    CandyType.BLUEBERRY -> R.string.candy_blueberry
    CandyType.ORCHID -> R.string.candy_orchid
}

fun candyMarker(type: CandyType): String = when (type) {
    CandyType.STRAWBERRY -> "+"
    CandyType.LEMON -> "o"
    CandyType.MINT -> "*"
    CandyType.BLUEBERRY -> "^"
    CandyType.ORCHID -> "="
}

fun candyTint(type: CandyType): Color = when (type) {
    CandyType.STRAWBERRY -> CandyStrawberry
    CandyType.LEMON -> CandyLemon
    CandyType.MINT -> CandyMint
    CandyType.BLUEBERRY -> CandyBlueberry
    CandyType.ORCHID -> CandyOrchid
}
