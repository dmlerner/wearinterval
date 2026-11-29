package com.alexdoe.wearinterval.timer

import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Represents the complete state of the interval timer
 */
data class TimerState(
    val currentLap: Int = 0,
    val totalLaps: Int = 20,
    val lapDuration: Duration = 60000.milliseconds,
    val restDuration: Duration = 0.milliseconds,
    val timeRemaining: Duration = 60000.milliseconds,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val isResting: Boolean = false  // True when in rest period between laps
) {
    /**
     * Calculate progress for the current lap (1.0 to 0.0 countdown style)
     */
    val lapProgress: Float
        get() = when {
            isResting && restDuration.inWholeMilliseconds > 0 -> {
                // During rest, show rest countdown
                timeRemaining.inWholeMilliseconds.toFloat() / restDuration.inWholeMilliseconds.toFloat()
            }
            isRunning && lapDuration.inWholeMilliseconds > 0 -> {
                // Countdown style: start at 1, go to 0
                timeRemaining.inWholeMilliseconds.toFloat() / lapDuration.inWholeMilliseconds.toFloat()
            }
            !isRunning && currentLap == 0 -> {
                1f  // Start with full ring when not running
            }
            else -> 0f
        }
    
    /**
     * Calculate overall workout progress (1.0 to 0.0 countdown style)
     */
    val overallProgress: Float
        get() = when {
            // Not yet started - show full ring
            !isRunning && currentLap == 0 -> 1f

            // Calculate countdown progress
            totalLaps > 0 -> {
                // How many complete laps remain (including current lap if running)
                val lapsRemaining = totalLaps - (currentLap - 1).coerceAtLeast(0)

                // Base progress from complete laps remaining
                val baseProgress = lapsRemaining.toFloat() / totalLaps.toFloat()

                // Subtract progress within current lap (if running)
                val currentLapProgress = if (isRunning && currentLap > 0 && lapDuration.inWholeMilliseconds > 0) {
                    // How much of the current lap is complete (1 - remaining)
                    val lapComplete = 1f - (timeRemaining.inWholeMilliseconds.toFloat() / lapDuration.inWholeMilliseconds.toFloat())
                    // Scale to overall progress
                    lapComplete / totalLaps.toFloat()
                } else 0f

                (baseProgress - currentLapProgress).coerceIn(0f, 1f)
            }

            else -> 1f
        }
    
    /**
     * Check if the workout is complete
     */
    val isComplete: Boolean
        get() = currentLap >= totalLaps && timeRemaining.inWholeMilliseconds == 0L
    
    /**
     * Check if the timer can be started
     */
    val canStart: Boolean
        get() = !isRunning || isPaused
    
    /**
     * Check if the timer can be paused
     */
    val canPause: Boolean
        get() = isRunning && !isPaused
    
    /**
     * Check if the timer can be stopped
     */
    val canStop: Boolean
        get() = isRunning
    
    /**
     * Get display text for lap counter
     */
    val lapDisplayText: String
        get() = when {
            !isRunning && currentLap == 0 -> "1/$totalLaps"
            else -> "$currentLap/$totalLaps"
        }
}