package com.alexdoe.wearinterval.domain

import com.alexdoe.wearinterval.timer.TimerState
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import java.util.UUID

/**
 * Immutable domain model representing a timer configuration.
 * This is the single source of truth for timer settings.
 */
data class TimerConfiguration(
    val laps: Int,
    val lapDuration: Duration,
    val restDuration: Duration = 0.seconds,
    val id: String = UUID.randomUUID().toString()
) {
    init {
        require(laps > 0) { "Laps must be positive" }
        require(lapDuration > Duration.ZERO) { "Lap duration must be positive" }
        require(restDuration >= Duration.ZERO) { "Rest duration must be non-negative" }
    }

    /**
     * Convert to TimerState for runtime timer operations
     */
    fun toTimerState(): TimerState = TimerState(
        totalLaps = laps,
        lapDuration = lapDuration,
        restDuration = restDuration,
        timeRemaining = lapDuration
    )

    /**
     * Convert to display format for tiles and history
     */
    fun toDisplayString(): String {
        val lapsStr = if (laps > 1) "${laps} x " else ""
        val durationStr = formatDuration(lapDuration)
        val restStr = if (restDuration > Duration.ZERO) " + ${formatDuration(restDuration)}" else ""
        return "$lapsStr$durationStr$restStr"
    }

    private fun formatDuration(duration: Duration): String {
        val totalSeconds = duration.inWholeSeconds
        return when {
            totalSeconds < 60 -> "${totalSeconds}s"
            totalSeconds < 3600 -> {
                val minutes = totalSeconds / 60
                val seconds = totalSeconds % 60
                if (seconds == 0L) "${minutes}m" else "${minutes}m${seconds}s"
            }
            else -> {
                val hours = totalSeconds / 3600
                val minutes = (totalSeconds % 3600) / 60
                if (minutes == 0L) "${hours}h" else "${hours}h${minutes}m"
            }
        }
    }

    companion object {
        /**
         * Default timer configuration
         */
        fun default() = TimerConfiguration(
            laps = 20,
            lapDuration = 60.seconds,
            restDuration = 0.seconds
        )

        /**
         * Create from Settings object for migration
         */
        fun fromSetting(setting: com.alexdoe.wearinterval.data.Setting): TimerConfiguration {
            return TimerConfiguration(
                laps = setting.laps,
                lapDuration = setting.duration,
                restDuration = setting.restDuration
            )
        }
    }
}