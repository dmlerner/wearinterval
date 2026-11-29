package com.alexdoe.wearinterval.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.alexdoe.wearinterval.domain.TimerConfiguration
import com.alexdoe.wearinterval.domain.TimerUseCase
import com.alexdoe.wearinterval.timer.TimerManager
import com.alexdoe.wearinterval.timer.TimerState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration

/**
 * ViewModel for timer UI state management using clean architecture.
 * Follows MVVM pattern with StateFlow for reactive UI updates.
 */
class TimerViewModel(
    private val timerUseCase: TimerUseCase,
    private val timerManager: TimerManager
) : ViewModel() {

    // UI State
    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    // Debouncing for configuration changes
    private var configurationUpdateJob: Job? = null
    private var pendingConfiguration: TimerConfiguration? = null

    // All UI state is now managed through the unified _uiState

    init {
        // Collect timer state from use case
        viewModelScope.launch {
            timerUseCase.timerState.collect { timerState ->
                _uiState.value = _uiState.value.copy(
                    timerState = timerState,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Handle timer events from UI
     */
    fun handleEvent(event: TimerEvent) {
        viewModelScope.launch {
            when (event) {
                is TimerEvent.Initialize -> {
                    _uiState.value = _uiState.value.copy(isLoading = true)
                    if (event.configuration != null) {
                        timerUseCase.initializeWithConfiguration(event.configuration)
                    } else {
                        timerUseCase.initializeWithDefault()
                    }
                }
                
                is TimerEvent.PlayPause -> {
                    timerManager.togglePlayPause(
                        currentState = _uiState.value.timerState,
                        onStateUpdate = { /* StateFlow handles updates */ },
                        onFlashUpdate = { flash -> 
                            _uiState.value = _uiState.value.copy(isFlashing = flash)
                        }
                    )
                }
                
                is TimerEvent.Stop -> {
                    timerManager.stopTimer(
                        currentState = _uiState.value.timerState,
                        onStateUpdate = { /* StateFlow handles updates */ }
                    )
                }
                
                is TimerEvent.DismissAlarm -> {
                    _uiState.value = _uiState.value.copy(isAlarmActive = false)
                    timerManager.dismissAlarmAndContinue(
                        currentState = _uiState.value.timerState,
                        onStateUpdate = { /* StateFlow handles updates */ },
                        onFlashUpdate = { flash -> 
                            _uiState.value = _uiState.value.copy(isFlashing = flash)
                        }
                    )
                }
                
                is TimerEvent.ConfigurationChanged -> {
                    Log.d("TimerViewModel", "ConfigurationChanged received: laps=${event.laps}, lapDuration=${event.lapDuration}, restDuration=${event.restDuration}")
                    
                    timerUseCase.updateConfigurationFromSettings(
                        laps = event.laps,
                        lapDuration = event.lapDuration,
                        restDuration = event.restDuration
                    )
                    
                    Log.d("TimerViewModel", "Configuration update completed")
                }
                
                is TimerEvent.ResetToDefault -> {
                    timerUseCase.resetToDefault()
                }
            }
        }
    }

    /**
     * Get configuration history for tiles and UI
     */
    fun getConfigurationHistory() = timerUseCase.getConfigurationHistory()

    /**
     * Set alarm active state (called when alarm starts/stops)
     */
    fun setAlarmActive(active: Boolean) {
        _uiState.value = _uiState.value.copy(isAlarmActive = active)
    }

    /**
     * Clear flash state
     */
    fun clearFlash() {
        _uiState.value = _uiState.value.copy(isFlashing = false)
    }
}

/**
 * UI State data class
 */
data class TimerUiState(
    val timerState: TimerState = TimerState(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val isFlashing: Boolean = false,
    val isAlarmActive: Boolean = false
)

/**
 * Timer events that can be triggered from UI
 */
sealed class TimerEvent {
    data class Initialize(val configuration: TimerConfiguration? = null) : TimerEvent()
    object PlayPause : TimerEvent()
    object Stop : TimerEvent()
    object DismissAlarm : TimerEvent()
    data class ConfigurationChanged(
        val laps: Int,
        val lapDuration: Duration,
        val restDuration: Duration
    ) : TimerEvent()
    object ResetToDefault : TimerEvent()
}

/**
 * ViewModel Factory for dependency injection
 */
class TimerViewModelFactory(
    private val timerUseCase: TimerUseCase,
    private val timerManager: TimerManager
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TimerViewModel::class.java)) {
            return TimerViewModel(timerUseCase, timerManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}