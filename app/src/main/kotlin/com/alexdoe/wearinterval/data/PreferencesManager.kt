package com.alexdoe.wearinterval.data

import android.content.Context
import android.content.SharedPreferences
import com.alexdoe.wearinterval.ui.theme.AppColors
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class PreferencesManager(context: Context) {
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences("WearIntervalPrefs", Context.MODE_PRIVATE)
    
    companion object {
        // Keys
        private const val KEY_LAPS = "laps"
        private const val KEY_TIME_MS = "time_ms"
        private const val KEY_REST_MS = "rest_ms"
        private const val KEY_VIBRATE = "vibrate"
        private const val KEY_BEEP = "beep"
        private const val KEY_FLASH = "flash"
        private const val KEY_AUTO_MODE = "auto_mode"
        
        // Default values
        const val DEFAULT_LAPS = 20
        val DEFAULT_DURATION = 60.seconds
        val DEFAULT_REST_DURATION = 0.seconds
        const val DEFAULT_VIBRATE = true
        const val DEFAULT_BEEP = false
        const val DEFAULT_FLASH = false
        const val DEFAULT_AUTO_MODE = true
        
        // Colors are now hardcoded in AppColors
    }
    
    // Laps
    var laps: Int
        get() = sharedPreferences.getInt(KEY_LAPS, DEFAULT_LAPS)
        set(value) = sharedPreferences.edit().putInt(KEY_LAPS, value).apply()
    
    // Duration
    var duration: Duration
        get() = sharedPreferences.getLong(KEY_TIME_MS, DEFAULT_DURATION.inWholeMilliseconds).milliseconds
        set(value) = sharedPreferences.edit().putLong(KEY_TIME_MS, value.inWholeMilliseconds).apply()
    
    // Rest duration between laps
    var restDuration: Duration
        get() = sharedPreferences.getLong(KEY_REST_MS, DEFAULT_REST_DURATION.inWholeMilliseconds).milliseconds
        set(value) = sharedPreferences.edit().putLong(KEY_REST_MS, value.inWholeMilliseconds).apply()
    
    // Notifications
    var vibrateEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_VIBRATE, DEFAULT_VIBRATE)
        set(value) = sharedPreferences.edit().putBoolean(KEY_VIBRATE, value).apply()
    
    var beepEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_BEEP, DEFAULT_BEEP)
        set(value) = sharedPreferences.edit().putBoolean(KEY_BEEP, value).apply()
    
    var flashEnabled: Boolean
        get() = sharedPreferences.getBoolean(KEY_FLASH, DEFAULT_FLASH)
        set(value) = sharedPreferences.edit().putBoolean(KEY_FLASH, value).apply()
    
    var autoMode: Boolean
        get() = sharedPreferences.getBoolean(KEY_AUTO_MODE, DEFAULT_AUTO_MODE)
        set(value) = sharedPreferences.edit().putBoolean(KEY_AUTO_MODE, value).apply()
    
    // Hard-coded colors from AppColors
    val outerColor = AppColors.outerRing
    val innerColor = AppColors.innerRing  
    val textColor = AppColors.text
    val backgroundColor = AppColors.background
}