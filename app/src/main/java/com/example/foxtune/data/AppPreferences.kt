package com.example.foxtune.data

import android.content.Context
import androidx.core.content.edit

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var lastFilterUpdateMillis: Long
        get() = prefs.getLong(KEY_LAST_FILTER_UPDATE, 0L)
        set(value) = prefs.edit { putLong(KEY_LAST_FILTER_UPDATE, value) }

    /** Cumulative ads blocked across all sessions — persisted to disk. */
    var totalAdsBlocked: Long
        get() = prefs.getLong(KEY_TOTAL_ADS, 0L)
        set(value) = prefs.edit { putLong(KEY_TOTAL_ADS, value) }

    companion object {
        private const val PREFS_NAME          = "foxtune_prefs"
        private const val KEY_LAST_FILTER_UPDATE = "last_filter_update"
        private const val KEY_TOTAL_ADS       = "total_ads_blocked"
    }
}
