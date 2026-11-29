package com.alexdoe.wearinterval.ui.adapters

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.alexdoe.wearinterval.timer.TimerState
import com.alexdoe.wearinterval.ui.components.ControlButtons
import com.alexdoe.wearinterval.ui.components.ProgressRings
import com.alexdoe.wearinterval.ui.components.TimerDisplay

/**
 * Adapter functions that convert TimerState to component-specific parameters.
 * These provide adapter functions to connect TimerState with UI components.
 */

@Composable
fun TimerStateProgressRings(
    timerState: TimerState,
    modifier: Modifier = Modifier,
    outerColor: Color = Color.Blue,
    innerColor: Color = Color.Green
) {
    ProgressRings(
        outerProgress = timerState.overallProgress,
        innerProgress = timerState.lapProgress,
        outerColor = outerColor,
        innerColor = innerColor,
        modifier = modifier
    )
}

@Composable 
fun TimerStateDisplay(
    timerState: TimerState,
    modifier: Modifier = Modifier,
    textColor: Color = Color.White,
    accentColor: Color = Color.Green
) {
    TimerDisplay(
        timeRemaining = timerState.timeRemaining,
        lapDuration = timerState.lapDuration,
        currentLap = timerState.currentLap,
        totalLaps = timerState.totalLaps,
        isRunning = timerState.isRunning,
        isResting = timerState.isResting,
        textColor = textColor,
        accentColor = accentColor,
        modifier = modifier
    )
}

@Composable
fun TimerStateControlButtons(
    timerState: TimerState,
    onPlayPauseClick: () -> Unit,
    onStopClick: () -> Unit,
    playPauseColor: Color = Color.Green,
    stopColor: Color = Color.Red,
    modifier: Modifier = Modifier
) {
    ControlButtons(
        isRunning = timerState.isRunning,
        isPaused = timerState.isPaused,
        onPlayPauseClick = onPlayPauseClick,
        onStopClick = onStopClick,
        playPauseColor = playPauseColor,
        stopColor = stopColor,
        modifier = modifier
    )
}