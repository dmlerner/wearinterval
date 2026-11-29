package com.alexdoe.wearinterval.domain

import com.alexdoe.wearinterval.timer.TimerState
import kotlinx.coroutines.flow.Flow
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Use case for timer operations. Encapsulates all business logic for timer functionality.
 * This is where timer state management and business rules are handled.
 */
class TimerUseCase(
    private val repository: TimerRepository
) {

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    /**
     * Initialize with a specific configuration (e.g., from tile selection)
     */
    suspend fun initializeWithConfiguration(config: TimerConfiguration) {
        // Initialized with configuration: $config
        repository.updateCurrentConfiguration(config)
        _timerState.value = config.toTimerState()
    }

    /**
     * Initialize with default configuration
     */
    suspend fun initializeWithDefault() {
        val config = repository.getDefaultConfiguration()
        // Initialized with default configuration: $config
        _timerState.value = config.toTimerState()
    }

    /**
     * Start timer with current configuration
     */
    suspend fun startTimer(): TimerConfiguration {
        val currentState = _timerState.value
        val config = TimerConfiguration(
            laps = currentState.totalLaps,
            lapDuration = currentState.lapDuration,
            restDuration = currentState.restDuration
        )
        
        // Started timer with config: $config
        
        // Add to history when starting
        repository.addToHistory(config)
        
        // Update current configuration
        repository.updateCurrentConfiguration(config)
        
        return config
    }

    /**
     * Stop timer and reset to stopped state
     */
    suspend fun stopTimer() {
        val config = repository.getCurrentConfiguration()
        // Stopped timer, reset to config: $config
        
        _timerState.value = config.toTimerState()
    }

    /**
     * Update timer state (called by timer manager during countdown)
     */
    fun updateTimerState(newState: TimerState) {
        _timerState.value = newState
    }

    /**
     * Get current timer configuration
     */
    suspend fun getCurrentConfiguration(): TimerConfiguration {
        return repository.getCurrentConfiguration()
    }

    /**
     * Update configuration from settings screen
     */
    suspend fun updateConfigurationFromSettings(
        laps: Int,
        lapDuration: Duration,
        restDuration: Duration
    ) {
        val config = TimerConfiguration(
            laps = laps,
            lapDuration = lapDuration,
            restDuration = restDuration
        )
        
        Log.d("TimerUseCase", "updateConfigurationFromSettings called with config: $config")
        
        // Update default preferences
        repository.updateDefaultConfiguration(config)
        Log.d("TimerUseCase", "Updated default configuration in repository")
        
        // Always update configuration - intelligently adjust if timer is running
        val currentState = _timerState.value
        repository.updateCurrentConfiguration(config)
        Log.d("TimerUseCase", "Updated current configuration in repository")
        
        if (!currentState.isRunning) {
            // Timer is stopped - simply apply new configuration
            val newState = config.toTimerState()
            _timerState.value = newState
            Log.d("TimerUseCase", "Timer stopped - applied new state: $newState")
        } else {
            // Timer is running - maintain elapsed percentage
            val currentDuration = if (currentState.isResting) currentState.restDuration else currentState.lapDuration
            val newDuration = if (currentState.isResting) config.restDuration else config.lapDuration
            
            // Calculate elapsed percentage of current interval
            val elapsedTime = currentDuration - currentState.timeRemaining
            val elapsedPercentage = if (currentDuration.inWholeMilliseconds > 0) {
                elapsedTime.inWholeMilliseconds.toDouble() / currentDuration.inWholeMilliseconds.toDouble()
            } else {
                0.0
            }
            
            // Apply elapsed percentage to new duration
            val newElapsedTime = (newDuration.inWholeMilliseconds * elapsedPercentage).toLong().milliseconds
            val newTimeRemaining = newDuration - newElapsedTime
            
            // Update state with new configuration but preserve timing context
            _timerState.value = currentState.copy(
                totalLaps = config.laps,
                lapDuration = config.lapDuration,
                restDuration = config.restDuration,
                timeRemaining = newTimeRemaining.coerceAtLeast(0.milliseconds)
            )
        }
    }

    /**
     * Reset to default configuration
     */
    suspend fun resetToDefault() {
        repository.resetToDefault()
        val config = repository.getCurrentConfiguration()
        _timerState.value = config.toTimerState()
        // Reset to default configuration: $config
    }

    /**
     * Get configuration history for tiles
     */
    fun getConfigurationHistory(): Flow<List<TimerConfiguration>> {
        return repository.getConfigurationHistory()
    }

    /**
     * Get notification settings
     */
    suspend fun getNotificationSettings(): NotificationSettings {
        return repository.getNotificationSettings()
    }

    /**
     * Update notification settings
     */
    suspend fun updateNotificationSettings(settings: NotificationSettings) {
        repository.updateNotificationSettings(settings)
    }

    /**
     * Check if current configuration differs from user's default
     */
    suspend fun hasCustomConfiguration(): Boolean {
        val current = repository.getCurrentConfiguration()
        val default = repository.getDefaultConfiguration()
        return current != default
    }
}