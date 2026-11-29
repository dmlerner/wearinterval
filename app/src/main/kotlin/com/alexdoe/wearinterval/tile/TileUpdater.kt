package com.alexdoe.wearinterval.tile

import android.content.Context
import android.content.SharedPreferences
import androidx.wear.tiles.TileService
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Helper class to update tile data from the timer
 */
class TileUpdater(private val context: Context) {
    
    companion object {
        const val TILE_PREFS = "TileState"
        const val KEY_IS_RUNNING = "is_running"
        const val KEY_IS_PAUSED = "is_paused"
        const val KEY_TIME_REMAINING = "time_remaining_ms"
        const val KEY_CURRENT_LAP = "current_lap"
        const val KEY_TOTAL_LAPS = "total_laps"
        const val KEY_IS_REST = "is_rest"
        const val KEY_LAP_DURATION = "lap_duration_ms"
        const val KEY_REST_DURATION = "rest_duration_ms"
        const val KEY_LAST_UPDATE = "last_update_ms"
        
        fun readState(context: Context): TileState {
            val prefs = context.getSharedPreferences(TILE_PREFS, Context.MODE_PRIVATE)
            return TileState(
                isRunning = prefs.getBoolean(KEY_IS_RUNNING, false),
                isPaused = prefs.getBoolean(KEY_IS_PAUSED, false),
                timeRemaining = prefs.getLong(KEY_TIME_REMAINING, 0L).milliseconds,
                currentLap = prefs.getInt(KEY_CURRENT_LAP, 1),
                totalLaps = prefs.getInt(KEY_TOTAL_LAPS, 20),
                isRest = prefs.getBoolean(KEY_IS_REST, false),
                lapDuration = prefs.getLong(KEY_LAP_DURATION, 60000L).milliseconds,
                restDuration = prefs.getLong(KEY_REST_DURATION, 0L).milliseconds
            )
        }
    }
    
    private val tilePrefs: SharedPreferences = context.getSharedPreferences(TILE_PREFS, Context.MODE_PRIVATE)
    
    fun updateTimerRunning(
        timeRemaining: Duration,
        currentLap: Int,
        totalLaps: Int,
        isRest: Boolean,
        lapDuration: Duration,
        restDuration: Duration
    ) {
        tilePrefs.edit()
            .putBoolean(KEY_IS_RUNNING, true)
            .putBoolean(KEY_IS_PAUSED, false)
            .putLong(KEY_TIME_REMAINING, timeRemaining.inWholeMilliseconds)
            .putInt(KEY_CURRENT_LAP, currentLap)
            .putInt(KEY_TOTAL_LAPS, totalLaps)
            .putBoolean(KEY_IS_REST, isRest)
            .putLong(KEY_LAP_DURATION, lapDuration.inWholeMilliseconds)
            .putLong(KEY_REST_DURATION, restDuration.inWholeMilliseconds)
            .putLong(KEY_LAST_UPDATE, System.currentTimeMillis())
            .apply()
        
        requestTileUpdate()
    }
    
    fun updateTimerPaused(
        timeRemaining: Duration,
        currentLap: Int,
        totalLaps: Int,
        isRest: Boolean
    ) {
        tilePrefs.edit()
            .putBoolean(KEY_IS_RUNNING, true)
            .putBoolean(KEY_IS_PAUSED, true)
            .putLong(KEY_TIME_REMAINING, timeRemaining.inWholeMilliseconds)
            .putInt(KEY_CURRENT_LAP, currentLap)
            .putInt(KEY_TOTAL_LAPS, totalLaps)
            .putBoolean(KEY_IS_REST, isRest)
            .putLong(KEY_LAST_UPDATE, System.currentTimeMillis())
            .apply()
        
        requestTileUpdate()
    }
    
    fun updateTimerStopped() {
        tilePrefs.edit()
            .putBoolean(KEY_IS_RUNNING, false)
            .putBoolean(KEY_IS_PAUSED, false)
            .putLong(KEY_LAST_UPDATE, System.currentTimeMillis())
            .apply()
        
        requestTileUpdate()
    }
    
    private fun requestTileUpdate() {
        // Request tile update
        TileService.getUpdater(context)
            .requestUpdate(com.alexdoe.wearinterval.IntervalTimerTileService::class.java)
    }
}

data class TileState(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val timeRemaining: Duration = Duration.ZERO,
    val currentLap: Int = 1,
    val totalLaps: Int = 20,
    val isRest: Boolean = false,
    val lapDuration: Duration = 60.milliseconds,
    val restDuration: Duration = Duration.ZERO
)