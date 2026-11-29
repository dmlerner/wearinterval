package com.alexdoe.wearinterval.timer

import android.content.Context
import android.content.Intent
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.alexdoe.wearinterval.TimerService
import com.alexdoe.wearinterval.domain.NotificationSettings
import com.alexdoe.wearinterval.domain.TimerUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

/**
 * TimerManager implementation using clean architecture.
 * Integrates with TimerUseCase for business logic and maintains
 * proper separation of concerns.
 */
class TimerManager(
    private val context: Context,
    private val timerUseCase: TimerUseCase,
    private val notificationManager: NotificationManager,
    private val coroutineScope: CoroutineScope
) {
    companion object {
        private const val TAG = "TimerManager"
    }

    private var currentTimer: CountDownTimer? = null
    private val animationInterval = 50.milliseconds
    private var notificationSettings: NotificationSettings? = null

    private suspend fun getNotificationSettings(): NotificationSettings {
        if (notificationSettings == null) {
            notificationSettings = timerUseCase.getNotificationSettings()
        }
        return notificationSettings!!
    }

    /**
     * Start a new lap of the timer
     */
    fun startNextLap(
        currentState: TimerState,
        lapToStart: Int? = null,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit = {}
    ) {
        val newLap = lapToStart ?: (currentState.currentLap + 1)
        val lapDuration = currentState.lapDuration
        
        val newState = createLapState(currentState, newLap, lapDuration)
        updateStateAndNotify(newState, onStateUpdate)
        
        startServiceIfNeeded(newLap)
        setupTimer(newState, lapDuration, onStateUpdate, onFlashUpdate)
    }

    private fun createLapState(currentState: TimerState, newLap: Int, lapDuration: Duration): TimerState {
        return TimerState(
            currentLap = newLap,
            totalLaps = currentState.totalLaps,
            restDuration = currentState.restDuration,
            timeRemaining = lapDuration,
            lapDuration = lapDuration,
            isRunning = true,
            isPaused = false
        )
    }

    private fun updateStateAndNotify(state: TimerState, onStateUpdate: (TimerState) -> Unit) {
        timerUseCase.updateTimerState(state)
        onStateUpdate(state)
    }

    private fun startServiceIfNeeded(lapNumber: Int) {
        if (lapNumber == 1) {
            val serviceIntent = Intent(context, TimerService::class.java).apply {
                action = TimerService.ACTION_START
            }
            context.startService(serviceIntent)
        }
    }

    private fun setupTimer(
        state: TimerState,
        lapDuration: Duration,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        // Cancel previous timer
        currentTimer?.cancel()
        
        // Use a minimum duration of 300ms to ensure pause button can be pressed
        val effectiveDuration = maxOf(lapDuration, 300.milliseconds)
        
        currentTimer = createCountDownTimer(
            state, lapDuration, effectiveDuration, onStateUpdate, onFlashUpdate
        ).start()
    }

    private fun createCountDownTimer(
        state: TimerState,
        lapDuration: Duration,
        effectiveDuration: Duration,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ): CountDownTimer {
        return object : CountDownTimer(
            effectiveDuration.toLong(DurationUnit.MILLISECONDS),
            animationInterval.toLong(DurationUnit.MILLISECONDS)
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingTime = calculateRemainingTime(millisUntilFinished, lapDuration, effectiveDuration)
                val tickState = createTickState(state, remainingTime)
                updateStateAndNotify(tickState, onStateUpdate)
            }
            
            override fun onFinish() {
                val finishedState = createFinishedState(state)
                timerUseCase.updateTimerState(finishedState)
                handleLapComplete(finishedState, onStateUpdate, onFlashUpdate)
            }
        }
    }

    private fun calculateRemainingTime(
        millisUntilFinished: Long,
        lapDuration: Duration,
        effectiveDuration: Duration
    ): Duration {
        return if (lapDuration < 300.milliseconds) {
            val progress = millisUntilFinished.toFloat() / effectiveDuration.toLong(DurationUnit.MILLISECONDS).toFloat()
            (lapDuration.toLong(DurationUnit.MILLISECONDS) * progress).toLong().milliseconds
        } else {
            minOf(millisUntilFinished.milliseconds, lapDuration)
        }
    }

    private fun createTickState(originalState: TimerState, remainingTime: Duration): TimerState {
        return TimerState(
            currentLap = originalState.currentLap,
            totalLaps = originalState.totalLaps,
            lapDuration = originalState.lapDuration,
            restDuration = originalState.restDuration,
            timeRemaining = remainingTime,
            isRunning = true,
            isPaused = false
        )
    }

    private fun createFinishedState(originalState: TimerState): TimerState {
        return TimerState(
            currentLap = originalState.currentLap,
            totalLaps = originalState.totalLaps,
            lapDuration = originalState.lapDuration,
            restDuration = originalState.restDuration,
            timeRemaining = Duration.ZERO,
            isRunning = true,
            isPaused = false
        )
    }

    /**
     * Handle lap completion - unchanged from original implementation
     */
    private fun handleLapComplete(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        Log.d(TAG, "Lap ${currentState.currentLap} finished, totalLaps=${currentState.totalLaps}")
        
        if (currentState.currentLap < currentState.totalLaps) {
            handleIntermediateLap(currentState, onStateUpdate, onFlashUpdate)
        } else {
            handleWorkoutComplete(currentState, onStateUpdate, onFlashUpdate)
        }
    }

    /**
     * Handle intermediate lap completion
     */
    private fun handleIntermediateLap(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        coroutineScope.launch {
            val settings = getNotificationSettings()
            val restDuration = currentState.restDuration
            
            if (settings.autoMode) {
                // Auto mode - play notification
                Log.d(TAG, "Lap ${currentState.currentLap} complete (auto mode)")
                notificationManager.playNotification(onFlashUpdate = onFlashUpdate)
                
                // Update display to show 0
                val zeroState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    restDuration = restDuration,
                    timeRemaining = Duration.ZERO,
                    isRunning = true,
                    isPaused = false,
                    isResting = false
                )
                timerUseCase.updateTimerState(zeroState)
                onStateUpdate(zeroState)
                
                // Check if we should start rest or next lap
                Handler(Looper.getMainLooper()).postDelayed({
                    if (restDuration > Duration.ZERO) {
                        Log.d(TAG, "Starting rest period: $restDuration")
                        startRestPeriod(currentState, onStateUpdate, onFlashUpdate)
                    } else {
                        Log.d(TAG, "No rest period, starting next lap")
                        startNextLap(currentState, currentState.currentLap + 1, onStateUpdate, onFlashUpdate)
                    }
                }, 500)
            } else {
                // Manual mode - start continuous alarm
                Log.d(TAG, "Lap ${currentState.currentLap} complete, starting alarm (manual mode)")
                val pausedState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    restDuration = restDuration,
                    timeRemaining = Duration.ZERO,
                    isPaused = true,
                    isRunning = true,  // Keep running state for intermediate laps
                    isResting = false
                )
                timerUseCase.updateTimerState(pausedState)
                onStateUpdate(pausedState)
                notificationManager.startContinuousAlarm(onFlashUpdate)
            }
        }
    }

    /**
     * Start rest period between laps - largely unchanged
     */
    private fun startRestPeriod(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        val restDuration = currentState.restDuration
        
        // Update state to show rest period
        val restState = TimerState(
            currentLap = currentState.currentLap,
            totalLaps = currentState.totalLaps,
            lapDuration = currentState.lapDuration,
            restDuration = restDuration,
            timeRemaining = restDuration,
            isRunning = true,
            isPaused = false,
            isResting = true
        )
        timerUseCase.updateTimerState(restState)
        onStateUpdate(restState)
        
        // Cancel previous timer
        currentTimer?.cancel()
        
        // Use minimum duration for very short rest periods
        val effectiveDuration = maxOf(restDuration, 300.milliseconds)
        
        currentTimer = object : CountDownTimer(
            effectiveDuration.toLong(DurationUnit.MILLISECONDS),
            animationInterval.toLong(DurationUnit.MILLISECONDS)
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingTime = if (restDuration < 300.milliseconds) {
                    val progress = millisUntilFinished.toFloat() / effectiveDuration.toLong(DurationUnit.MILLISECONDS).toFloat()
                    (restDuration.toLong(DurationUnit.MILLISECONDS) * progress).toLong().milliseconds
                } else {
                    minOf(millisUntilFinished.milliseconds, restDuration)
                }
                
                val tickState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    restDuration = restDuration,
                    timeRemaining = remainingTime,
                    isRunning = true,
                    isPaused = false,
                    isResting = true
                )
                timerUseCase.updateTimerState(tickState)
                onStateUpdate(tickState)
            }
            
            override fun onFinish() {
                handleRestComplete(currentState, onStateUpdate, onFlashUpdate)
            }
        }.start()
    }

    /**
     * Handle rest period completion
     */
    private fun handleRestComplete(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        coroutineScope.launch {
            val settings = getNotificationSettings()
            
            Log.d(TAG, "Rest period complete after lap ${currentState.currentLap}")
            
            if (settings.autoMode) {
                // Auto mode - play notification and start next lap
                notificationManager.playNotification(onFlashUpdate = onFlashUpdate)
                
                // Update display briefly
                val zeroState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    restDuration = currentState.restDuration,
                    timeRemaining = Duration.ZERO,
                    isRunning = true,
                    isPaused = false,
                    isResting = false
                )
                timerUseCase.updateTimerState(zeroState)
                onStateUpdate(zeroState)
                
                // Start next lap after brief pause
                Handler(Looper.getMainLooper()).postDelayed({
                    startNextLap(currentState, currentState.currentLap + 1, onStateUpdate, onFlashUpdate)
                }, 500)
            } else {
                // Manual mode - start alarm for next lap
                Log.d(TAG, "Rest complete, starting alarm for next lap (manual mode)")
                val pausedState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    restDuration = currentState.restDuration,
                    timeRemaining = Duration.ZERO,
                    isPaused = true,
                    isRunning = true,
                    isResting = true  // Keep isResting true until alarm is dismissed
                )
                timerUseCase.updateTimerState(pausedState)
                onStateUpdate(pausedState)
                notificationManager.startContinuousAlarm(onFlashUpdate)
            }
        }
    }

    /**
     * Handle workout completion
     */
    private fun handleWorkoutComplete(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        coroutineScope.launch {
            val settings = getNotificationSettings()
            
            if (settings.autoMode) {
                // Auto mode - play triple notification and stop
                Log.d(TAG, "WORKOUT COMPLETE - Playing TRIPLE notification!")
                notificationManager.playTripleNotification(onFlashUpdate)
                
                val completeState = TimerState(
                    currentLap = currentState.currentLap,
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    timeRemaining = Duration.ZERO,
                    isRunning = false,
                    isPaused = false
                )
                timerUseCase.updateTimerState(completeState)
                onStateUpdate(completeState)
                
                Handler(Looper.getMainLooper()).postDelayed({
                    stopTimer(currentState, onStateUpdate)
                }, 1500) // Longer delay for triple notification
            } else {
                // Manual mode - DO NOT restart timer, just pause with alarm
                Log.d(TAG, "Final lap complete - starting manual alarm for lap ${currentState.currentLap} of ${currentState.totalLaps}")
                
                // Cancel any running timer to prevent restart
                currentTimer?.cancel()
                currentTimer = null
                
                // Set final state with alarm
                val finalState = TimerState(
                    currentLap = currentState.totalLaps,  // Ensure we're on the final lap
                    totalLaps = currentState.totalLaps,
                    lapDuration = currentState.lapDuration,
                    timeRemaining = Duration.ZERO,
                    isPaused = true,
                    isRunning = false
                )
                timerUseCase.updateTimerState(finalState)
                onStateUpdate(finalState)
                notificationManager.startContinuousAlarm(onFlashUpdate)
            }
        }
    }

    /**
     * Toggle between play and pause - now uses repository pattern
     */
    fun togglePlayPause(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit = {}
    ) {
        when {
            !currentState.isRunning -> {
                // Start workout using current state values (preserves tile-selected values)
                coroutineScope.launch {
                    timerUseCase.startTimer() // Add to history
                    
                    startNextLap(
                        currentState,
                        1,
                        onStateUpdate,
                        onFlashUpdate
                    )
                }
            }
            currentState.isPaused -> {
                // Resume from pause
                resumeTimer(currentState, onStateUpdate, onFlashUpdate)
            }
            else -> {
                // Pause
                pauseTimer(currentState, onStateUpdate)
            }
        }
    }

    /**
     * Pause the timer
     */
    fun pauseTimer(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit
    ) {
        currentTimer?.cancel()
        notificationManager.stopAlarm()
        
        val pausedState = TimerState(
            currentLap = currentState.currentLap,
            totalLaps = currentState.totalLaps,
            lapDuration = currentState.lapDuration,
            timeRemaining = currentState.timeRemaining,
            isRunning = currentState.isRunning,
            isPaused = true
        )
        timerUseCase.updateTimerState(pausedState)
        onStateUpdate(pausedState)
    }

    /**
     * Resume timer from pause
     */
    private fun resumeTimer(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        // Store the current lap and total laps to preserve them
        val currentLap = currentState.currentLap
        val totalLaps = currentState.totalLaps
        val lapDuration = currentState.lapDuration
        val timeToResume = currentState.timeRemaining
        
        val resumedState = TimerState(
            currentLap = currentLap,
            totalLaps = totalLaps,
            lapDuration = lapDuration,
            timeRemaining = timeToResume,
            isRunning = true,
            isPaused = false
        )
        timerUseCase.updateTimerState(resumedState)
        onStateUpdate(resumedState)
        
        // Use minimum duration for very short timers
        val effectiveDuration = maxOf(timeToResume, 300.milliseconds)
        
        currentTimer = object : CountDownTimer(
            effectiveDuration.toLong(DurationUnit.MILLISECONDS),
            animationInterval.toLong(DurationUnit.MILLISECONDS)
        ) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingTime = if (timeToResume < 300.milliseconds) {
                    val progress = millisUntilFinished.toFloat() / effectiveDuration.toLong(DurationUnit.MILLISECONDS).toFloat()
                    (timeToResume.toLong(DurationUnit.MILLISECONDS) * progress).toLong().milliseconds
                } else {
                    minOf(millisUntilFinished.milliseconds, timeToResume)
                }
                
                val tickState = TimerState(
                    currentLap = currentLap,
                    totalLaps = totalLaps,
                    lapDuration = lapDuration,
                    timeRemaining = remainingTime,
                    isRunning = true,
                    isPaused = false
                )
                timerUseCase.updateTimerState(tickState)
                onStateUpdate(tickState)
            }
            
            override fun onFinish() {
                // Create fresh state with correct lap information
                val finalState = TimerState(
                    currentLap = currentLap,
                    totalLaps = totalLaps,
                    lapDuration = lapDuration,
                    timeRemaining = Duration.ZERO,
                    isRunning = true,
                    isPaused = false
                )
                timerUseCase.updateTimerState(finalState)
                handleLapComplete(finalState, onStateUpdate, onFlashUpdate)
            }
        }.start()
    }

    /**
     * Stop the timer completely - now uses repository to preserve configuration
     */
    fun stopTimer(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit
    ) {
        Log.d(TAG, "stopTimer called - resetting from lap ${currentState.currentLap} to lap 0")
        currentTimer?.cancel()
        currentTimer = null
        notificationManager.stopAlarm()
        
        // Stop foreground service
        val serviceIntent = Intent(context, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        context.startService(serviceIntent)
        
        // Reset to stopped state using repository (preserves tile-selected configuration)
        coroutineScope.launch {
            timerUseCase.stopTimer()
            onStateUpdate(timerUseCase.timerState.value)
        }
    }

    /**
     * Dismiss alarm and continue to next lap or rest
     */
    fun dismissAlarmAndContinue(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit = {}
    ) {
        logDismissAlarmState(currentState)
        notificationManager.stopAlarm()
        
        coroutineScope.launch {
            when {
                currentState.isResting -> {
                    handleRestPeriodComplete(currentState, onStateUpdate, onFlashUpdate)
                }
                
                isIntermediateLapComplete(currentState) -> {
                    handleIntermediateLapAlarmDismissal(currentState, onStateUpdate, onFlashUpdate)
                }
                
                currentState.currentLap >= currentState.totalLaps -> {
                    handleFinalLapComplete(currentState, onStateUpdate, onFlashUpdate)
                }
                
                else -> {
                    Log.d(TAG, "Unexpected state in dismissAlarmAndContinue")
                }
            }
        }
    }

    private fun logDismissAlarmState(currentState: TimerState) {
        Log.d(TAG, "dismissAlarmAndContinue called:")
        Log.d(TAG, "  currentLap=${currentState.currentLap}")
        Log.d(TAG, "  totalLaps=${currentState.totalLaps}")
        Log.d(TAG, "  isResting=${currentState.isResting}")
        Log.d(TAG, "  isPaused=${currentState.isPaused}")
    }

    private fun isIntermediateLapComplete(currentState: TimerState): Boolean {
        return currentState.currentLap < currentState.totalLaps && 
               currentState.timeRemaining == Duration.ZERO && 
               !currentState.isResting
    }

    private fun handleRestPeriodComplete(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        Log.d(TAG, "Dismissing rest period alarm, starting lap ${currentState.currentLap + 1}")
        startNextLap(currentState, currentState.currentLap + 1, onStateUpdate, onFlashUpdate)
    }

    private fun handleIntermediateLapAlarmDismissal(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        val restDuration = currentState.restDuration
        
        if (restDuration > Duration.ZERO) {
            startRestAfterLap(currentState, onStateUpdate, onFlashUpdate)
        } else {
            startNextLapDirectly(currentState, onStateUpdate, onFlashUpdate)
        }
    }

    private fun startRestAfterLap(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        Log.d(TAG, "Starting rest period after lap ${currentState.currentLap}")
        
        val restReadyState = TimerState(
            currentLap = currentState.currentLap,
            totalLaps = currentState.totalLaps,
            lapDuration = currentState.lapDuration,
            restDuration = currentState.restDuration,
            timeRemaining = Duration.ZERO,
            isRunning = true,
            isPaused = false,
            isResting = false
        )
        startRestPeriod(restReadyState, onStateUpdate, onFlashUpdate)
    }

    private fun startNextLapDirectly(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        Log.d(TAG, "No rest configured, starting next lap: ${currentState.currentLap + 1}")
        startNextLap(currentState, currentState.currentLap + 1, onStateUpdate, onFlashUpdate)
    }

    private fun handleFinalLapComplete(
        currentState: TimerState,
        onStateUpdate: (TimerState) -> Unit,
        onFlashUpdate: (Boolean) -> Unit
    ) {
        Log.d(TAG, "Final lap complete (lap ${currentState.currentLap} of ${currentState.totalLaps})")
        Log.d(TAG, "Playing triple notification and stopping timer")
        notificationManager.playTripleNotification(onFlashUpdate)
        stopTimer(currentState, onStateUpdate)
    }
}