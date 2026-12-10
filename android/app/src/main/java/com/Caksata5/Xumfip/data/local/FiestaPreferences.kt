package com.Caksata5.Xumfip.data.local

import android.content.Context
import android.content.SharedPreferences

class FiestaPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun readString(key: String, fallback: String): String = store.getString(key, fallback) ?: fallback

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    fun writeString(key: String, value: String) {
        store.edit().putString(key, value).apply()
    }

    fun clearProgress(keys: List<String>) {
        val editor = store.edit()
        for (key in keys) {
            editor.remove(key)
        }
        editor.apply()
    }

    companion object {
        private const val STORE_NAME = "svveet_candy_fiesta_prefs"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_COINS = "coins"
        const val KEY_STAGE_STARS = "stage_stars"
        const val KEY_CANDY_CLEARED = "candy_cleared"
        const val KEY_ORDERS_SERVED = "orders_served"
        const val KEY_CASCADE_TWO_PLUS = "cascade_two_plus"
        const val KEY_STRIPED_MADE = "striped_made"
        const val KEY_PINATA_MADE = "pinata_made"
        const val KEY_BEST_CASCADE = "best_cascade"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_CLEAN_SWEEPS = "clean_sweeps"
        const val KEY_CLAIMED_MISSIONS = "claimed_missions"
        const val KEY_SWAP_INPUT = "swap_input"
        const val KEY_MOTION = "motion"
        const val KEY_IDLE_HINT = "idle_hint"
        const val KEY_COLOUR_MARKERS = "colour_markers"
    }
}
