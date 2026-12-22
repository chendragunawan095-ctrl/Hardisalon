package com.example.data

import android.content.Context

data class SalonFeeDefaults(
    val defaultFeeEnabled: Boolean = false,
    val defaultFeePercent: Long = 15L
)

object FeePreferences {
    private const val PREFS_NAME = "hardi_salon_fee_prefs"
    private const val KEY_FEE_ENABLED = "default_fee_enabled"
    private const val KEY_FEE_PERCENT = "default_fee_percent"

    fun load(context: Context): SalonFeeDefaults {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_FEE_ENABLED, false)
        val percent = prefs.getLong(KEY_FEE_PERCENT, 15L).coerceIn(0L, 100L)
        return SalonFeeDefaults(defaultFeeEnabled = enabled, defaultFeePercent = percent)
    }

    fun save(context: Context, enabled: Boolean, percent: Long) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_FEE_ENABLED, enabled)
            .putLong(KEY_FEE_PERCENT, percent.coerceIn(0L, 100L))
            .apply()
    }
}
