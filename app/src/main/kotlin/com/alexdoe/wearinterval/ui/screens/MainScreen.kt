package com.alexdoe.wearinterval.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.alexdoe.wearinterval.complication.ComplicationUpdater
// Using clean MVVM architecture
import com.alexdoe.wearinterval.tile.TileUpdater
import com.alexdoe.wearinterval.di.AppModule
import com.alexdoe.wearinterval.domain.TimerConfiguration
import com.alexdoe.wearinterval.ui.components.ControlButtons
import com.alexdoe.wearinterval.ui.components.ProgressRings
import com.alexdoe.wearinterval.ui.components.TimerDisplay
import com.alexdoe.wearinterval.ui.viewmodel.TimerEvent
import com.alexdoe.wearinterval.ui.viewmodel.TimerViewModel
import com.alexdoe.wearinterval.ui.viewmodel.TimerUiState
import com.alexdoe.wearinterval.utils.HapticFeedback
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    // Removed key parameter - no longer needed with clean MVVM architecture
    initialLaps: Int = -1,
    initialDurationMs: Long = -1L,
    initialRestDurationMs: Long = -1L
) {
    // Use ViewModel architecture
    MainScreenWithViewModel(modifier, initialLaps, initialDurationMs, initialRestDurationMs)
}

@Composable
private fun MainScreenWithViewModel(
    modifier: Modifier = Modifier,
    initialLaps: Int = -1,
    initialDurationMs: Long = -1L,
    initialRestDurationMs: Long = -1L
) {
    val context = LocalContext.current
    val appContainer = AppModule.getContainer(context)
    
    val timerViewModel: TimerViewModel = viewModel(
        factory = appContainer.getTimerViewModelFactory()
    )
    
    // Initialize timer configuration
    InitializeTimer(timerViewModel, initialLaps, initialDurationMs, initialRestDurationMs)
    
    // Collect unified UI state
    val uiState by timerViewModel.uiState.collectAsState()
    
    // Handle state changes for complications and tiles
    HandleTimerStateChanges(context, uiState, timerViewModel)
    
    // Render main UI
    MainScreenUI(
        modifier = modifier,
        uiState = uiState,
        timerViewModel = timerViewModel
    )
}

@Composable
private fun InitializeTimer(
    timerViewModel: TimerViewModel,
    initialLaps: Int,
    initialDurationMs: Long,
    initialRestDurationMs: Long
) {
    // Initialize with tile configuration if provided
    LaunchedEffect(initialLaps, initialDurationMs, initialRestDurationMs) {
        if (initialLaps != -1) {
            val config = TimerConfiguration(
                laps = initialLaps,
                lapDuration = initialDurationMs.milliseconds,
                restDuration = initialRestDurationMs.milliseconds
            )
            timerViewModel.handleEvent(TimerEvent.Initialize(config))
        } else {
            timerViewModel.handleEvent(TimerEvent.Initialize())
        }
    }

    // Handle key changes (returning from config screen)
    // Don't reinitialize on key change - config changes are handled via ConfigurationChanged events
}

@Composable
private fun HandleTimerStateChanges(
    context: Context,
    uiState: TimerUiState,
    timerViewModel: TimerViewModel
) {
    val complicationUpdater = remember { ComplicationUpdater(context) }
    val tileUpdater = remember { TileUpdater(context) }

    // Handle timer state changes for complications and tiles.
    // Key on a 1Hz projection of TimerState — the 50ms animation tick must not
    // be allowed to fan out to requestUpdateAll() (wakes the watch face) or to
    // tile updates. Complication/tile only render second-precision anyway.
    val timerState = uiState.timerState
    LaunchedEffect(
        timerState.isRunning,
        timerState.isPaused,
        timerState.isResting,
        timerState.currentLap,
        timerState.totalLaps,
        timerState.timeRemaining.inWholeSeconds,
    ) {
        android.util.Log.d("WearInterval", "State updated: lap=${timerState.currentLap}/${timerState.totalLaps}, running=${timerState.isRunning}, paused=${timerState.isPaused}, time=${timerState.timeRemaining}")

        complicationUpdater.requestUpdate()
        when {
            timerState.isRunning && !timerState.isPaused -> {
                tileUpdater.updateTimerRunning(
                    timeRemaining = timerState.timeRemaining,
                    currentLap = timerState.currentLap,
                    totalLaps = timerState.totalLaps,
                    isRest = timerState.isResting,
                    lapDuration = timerState.lapDuration,
                    restDuration = timerState.restDuration
                )
            }
            timerState.isPaused -> {
                tileUpdater.updateTimerPaused(
                    timeRemaining = timerState.timeRemaining,
                    currentLap = timerState.currentLap,
                    totalLaps = timerState.totalLaps,
                    isRest = timerState.isResting
                )
            }
            // else: timer stopped — tile stop update temporarily disabled (emulator crash)
        }

        // Check for alarm activation
        if (timerState.isPaused && !uiState.isAlarmActive && 
            (timerState.timeRemaining.inWholeMilliseconds == 0L)) {
            timerViewModel.setAlarmActive(true)
        }
    }

    // Flash effect for notifications
    LaunchedEffect(uiState.isFlashing) {
        if (uiState.isFlashing) {
            delay(200) // Flash duration
            timerViewModel.clearFlash()
        }
    }
}

@Composable
private fun MainScreenUI(
    modifier: Modifier,
    uiState: TimerUiState,
    timerViewModel: TimerViewModel
) {
    val context = LocalContext.current
    
    // Default colors
    val outerColor = Color(0xFF2196F3) // Blue
    val innerColor = Color(0xFF66BB6A) 
    val textColor = Color.White
    val backgroundColor = Color.Black

    // Main UI
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        // Flash overlay
        if (uiState.isFlashing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
            )
        }

        // Progress rings
        val timerState = uiState.timerState

        ProgressRings(
            outerProgress = timerState.overallProgress,
            innerProgress = timerState.lapProgress,
            outerColor = outerColor,
            innerColor = innerColor,
            modifier = Modifier.fillMaxSize()
        )

        // Central content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            // Timer display
            TimerDisplay(
                timeRemaining = timerState.timeRemaining,
                lapDuration = if (timerState.isResting) timerState.restDuration else timerState.lapDuration,
                currentLap = timerState.currentLap,
                totalLaps = timerState.totalLaps,
                isRunning = timerState.isRunning,
                isResting = timerState.isResting,
                textColor = textColor,
                accentColor = if (timerState.isResting) Color.Yellow else innerColor
            )

            // Control buttons
            ControlButtons(
                isRunning = timerState.isRunning,
                isPaused = timerState.isPaused,
                onPlayPauseClick = {
                    HapticFeedback.haptic(context)
                    timerViewModel.handleEvent(TimerEvent.PlayPause)
                },
                onStopClick = {
                    HapticFeedback.haptic(context)
                    timerViewModel.handleEvent(TimerEvent.Stop)
                },
                playPauseColor = innerColor,
                stopColor = if (timerState.isRunning) Color.Red else Color.DarkGray
            )
        }

        // Alarm dismissal overlay  
        if (uiState.isAlarmActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        HapticFeedback.haptic(context)
                        timerViewModel.handleEvent(TimerEvent.DismissAlarm)
                    }
            )
        }
    }
}