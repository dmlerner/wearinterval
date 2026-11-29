package com.alexdoe.wearinterval.domain

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for timer configuration management.
 * Single source of truth for all timer configuration data.
 */
interface TimerRepository {
    /**
     * Get the current timer configuration being used
     */
    suspend fun getCurrentConfiguration(): TimerConfiguration

    /**
     * Update the current timer configuration
     */
    suspend fun updateCurrentConfiguration(config: TimerConfiguration)

    /**
     * Get the default/preferred timer configuration from user preferences
     */
    suspend fun getDefaultConfiguration(): TimerConfiguration

    /**
     * Update the default timer configuration (saves to preferences)
     */
    suspend fun updateDefaultConfiguration(config: TimerConfiguration)

    /**
     * Get configuration history for tiles and quick access
     */
    fun getConfigurationHistory(): Flow<List<TimerConfiguration>>

    /**
     * Add a configuration to history (when user starts a timer)
     */
    suspend fun addToHistory(config: TimerConfiguration)

    /**
     * Get notification settings
     */
    suspend fun getNotificationSettings(): NotificationSettings

    /**
     * Update notification settings
     */
    suspend fun updateNotificationSettings(settings: NotificationSettings)

    /**
     * Reset current configuration to default
     */
    suspend fun resetToDefault()

    /**
     * Clear configuration history
     */
    suspend fun clearHistory()
}

/**
 * Notification settings for timer alerts
 */
data class NotificationSettings(
    val vibrateEnabled: Boolean = true,
    val beepEnabled: Boolean = false,
    val flashEnabled: Boolean = false,
    val autoMode: Boolean = true
)