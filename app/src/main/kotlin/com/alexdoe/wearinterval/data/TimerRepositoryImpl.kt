package com.alexdoe.wearinterval.data

import android.content.Context
import com.alexdoe.wearinterval.domain.NotificationSettings
import com.alexdoe.wearinterval.domain.TimerConfiguration
import com.alexdoe.wearinterval.domain.TimerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Implementation of TimerRepository that bridges with existing data sources
 * during the migration period.
 */
class TimerRepositoryImpl(
    private val context: Context,
    private val preferencesManager: PreferencesManager = PreferencesManager(context),
    private val historyManager: HistoryManager = HistoryManager(context)
) : TimerRepository {

    // Current configuration state - starts with default, can be overridden
    private val _currentConfiguration = MutableStateFlow<TimerConfiguration?>(null)
    private val mutex = Mutex()

    override suspend fun getCurrentConfiguration(): TimerConfiguration = mutex.withLock {
        _currentConfiguration.value ?: getDefaultConfiguration().also {
            _currentConfiguration.value = it
        }
    }

    override suspend fun updateCurrentConfiguration(config: TimerConfiguration) = mutex.withLock {
        _currentConfiguration.value = config
    }

    override suspend fun getDefaultConfiguration(): TimerConfiguration {
        return TimerConfiguration(
            laps = preferencesManager.laps,
            lapDuration = preferencesManager.duration,
            restDuration = preferencesManager.restDuration
        )
    }

    override suspend fun updateDefaultConfiguration(config: TimerConfiguration) {
        // Update preferences
        preferencesManager.laps = config.laps
        preferencesManager.duration = config.lapDuration
        preferencesManager.restDuration = config.restDuration
        
        // If no current config is set, make this the current config
        mutex.withLock {
            if (_currentConfiguration.value == null) {
                _currentConfiguration.value = config
            }
        }
    }

    override fun getConfigurationHistory(): Flow<List<TimerConfiguration>> {
        // Convert existing history to new domain model
        return historyManager.getHistoryFlow().map { settingsList ->
            settingsList.map { setting ->
                TimerConfiguration.fromSetting(setting)
            }
        }
    }

    override suspend fun addToHistory(config: TimerConfiguration) {
        // Convert to Setting format
        val setting = Setting(
            laps = config.laps,
            duration = config.lapDuration,
            restDuration = config.restDuration
        )
        historyManager.addSetting(setting)
    }

    override suspend fun getNotificationSettings(): NotificationSettings {
        return NotificationSettings(
            vibrateEnabled = preferencesManager.vibrateEnabled,
            beepEnabled = preferencesManager.beepEnabled,
            flashEnabled = preferencesManager.flashEnabled,
            autoMode = preferencesManager.autoMode
        )
    }

    override suspend fun updateNotificationSettings(settings: NotificationSettings) {
        preferencesManager.vibrateEnabled = settings.vibrateEnabled
        preferencesManager.beepEnabled = settings.beepEnabled
        preferencesManager.flashEnabled = settings.flashEnabled
        preferencesManager.autoMode = settings.autoMode
    }

    override suspend fun resetToDefault() = mutex.withLock {
        _currentConfiguration.value = getDefaultConfiguration()
    }

    override suspend fun clearHistory() {
        historyManager.clearHistory()
    }

    /**
     * Set current configuration from external source (e.g., tile selection)
     * without affecting default preferences
     */
    suspend fun setCurrentConfigurationFromExternal(config: TimerConfiguration) {
        updateCurrentConfiguration(config)
    }

    /**
     * Check if current configuration differs from default
     */
    suspend fun hasCustomConfiguration(): Boolean {
        val current = getCurrentConfiguration()
        val default = getDefaultConfiguration()
        return current != default
    }
}