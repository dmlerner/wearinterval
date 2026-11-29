package com.alexdoe.wearinterval.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
// Using clean architecture
import com.alexdoe.wearinterval.ui.components.LapsPicker
import com.alexdoe.wearinterval.ui.components.TimePicker
import com.alexdoe.wearinterval.ui.components.generateTimeValues
import com.alexdoe.wearinterval.ui.components.generateLapValues
import com.alexdoe.wearinterval.utils.HapticFeedback
import com.alexdoe.wearinterval.di.AppModule
import com.alexdoe.wearinterval.ui.viewmodel.TimerEvent
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Composable
fun TimeConfigScreen(
    modifier: Modifier = Modifier,
    initialLaps: Int = -1,
    initialDurationMs: Long = -1L,
    initialRestDurationMs: Long = -1L
) {
    val context = LocalContext.current
    val appContainer = AppModule.getContainer(context)
    val timerViewModel = viewModel<com.alexdoe.wearinterval.ui.viewmodel.TimerViewModel>(
        factory = appContainer.getTimerViewModelFactory()
    )
    
    // Get current state from ViewModel
    val uiState by timerViewModel.uiState.collectAsState()
    
    // Use tile-selected values if provided, otherwise fall back to current timer state
    val configLaps = if (initialLaps != -1) initialLaps else uiState.timerState.totalLaps
    val configDuration = if (initialDurationMs != -1L) initialDurationMs.milliseconds else uiState.timerState.lapDuration
    val configRestDuration = if (initialRestDurationMs != -1L) initialRestDurationMs.milliseconds else uiState.timerState.restDuration
    
    // Default background color
    val backgroundColor = Color.Black
    
    // Function to send configuration changes to ViewModel - using current state
    val updateConfiguration = remember {
        { laps: Int, lapDuration: Duration, restDuration: Duration ->
            Log.d("TimeConfigScreen", "updateConfiguration called: laps=$laps, lapDuration=$lapDuration, restDuration=$restDuration")
            timerViewModel.handleEvent(
                TimerEvent.ConfigurationChanged(
                    laps = laps,
                    lapDuration = lapDuration,
                    restDuration = restDuration
                )
            )
        }
    }
    
    // Helper functions that access current state at call time
    val updateLaps = remember(timerViewModel) {
        { newLaps: Int ->
            val currentState = timerViewModel.uiState.value.timerState
            updateConfiguration(newLaps, currentState.lapDuration, currentState.restDuration)
        }
    }
    
    val updateLapDuration = remember(timerViewModel) {
        { newDuration: Duration ->
            val currentState = timerViewModel.uiState.value.timerState
            updateConfiguration(currentState.totalLaps, newDuration, currentState.restDuration)
        }
    }
    
    val updateRestDuration = remember(timerViewModel) {
        { newDuration: Duration ->
            val currentState = timerViewModel.uiState.value.timerState
            updateConfiguration(currentState.totalLaps, currentState.lapDuration, newDuration)
        }
    }
    
    // Lap values for lap picker
    val lapValues = remember { generateLapValues() }
    
    // Create picker states that persist
    val lapPickerState = rememberPickerState(
        initialNumberOfOptions = lapValues.size,
        initiallySelectedOption = lapValues.indexOf(configLaps).takeIf { it >= 0 } ?: 0,
        repeatItems = false
    )
    
    // Time values for duration pickers
    val workTimeValues = remember { generateTimeValues(false) }
    val restTimeValues = remember { generateTimeValues(true) }
    
    // Create picker states for duration pickers
    val workPickerState = rememberPickerState(
        initialNumberOfOptions = workTimeValues.size,
        initiallySelectedOption = workTimeValues.indexOfFirst { it >= configDuration }.takeIf { it >= 0 } 
            ?: workTimeValues.indexOf(60.seconds),
        repeatItems = false
    )
    
    val restPickerState = rememberPickerState(
        initialNumberOfOptions = restTimeValues.size,
        initiallySelectedOption = restTimeValues.indexOfFirst { it >= configRestDuration }.takeIf { it >= 0 } 
            ?: 0,
        repeatItems = false
    )
    
    val coroutineScope = rememberCoroutineScope()
    
    // Sync picker states with ViewModel state changes when timer state changes
    LaunchedEffect(uiState.timerState.totalLaps, uiState.timerState.lapDuration, uiState.timerState.restDuration) {
        val lapIndex = lapValues.indexOf(uiState.timerState.totalLaps)
        if (lapIndex >= 0) {
            lapPickerState.scrollToOption(lapIndex)
        }
        
        val durationIndex = workTimeValues.indexOfFirst { it >= uiState.timerState.lapDuration }
        if (durationIndex >= 0) {
            workPickerState.scrollToOption(durationIndex)
        }
        
        val restIndex = restTimeValues.indexOfFirst { it >= uiState.timerState.restDuration }
        if (restIndex >= 0) {
            restPickerState.scrollToOption(restIndex)
        }
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Column 1: Laps picker with invisible touch region
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
            ) {
                LapsPicker(
                    initialLaps = uiState.timerState.totalLaps,
                    onLapsChange = updateLaps,
                    pickerState = lapPickerState
                )
                
                // Invisible touch region at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.BottomCenter)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    // Click: restore default (1 lap)
                                    HapticFeedback.haptic(context)
                                    updateLaps(1)
                                    val index = lapValues.indexOf(1)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            lapPickerState.scrollToOption(index)
                                        }
                                    }
                                },
                                onLongPress = {
                                    // Long press: infinite laps
                                    HapticFeedback.haptic(context)
                                    updateLaps(999)
                                    val index = lapValues.indexOf(999)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            lapPickerState.scrollToOption(index)
                                        }
                                    }
                                }
                            )
                        }
                )
            }
            
            // Column 2: Work duration picker with invisible touch region
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
            ) {
                TimePicker(
                    initialDuration = uiState.timerState.lapDuration,
                    onTimeChange = updateLapDuration,
                    includeZero = false,  // No 0 for work duration
                    pickerState = workPickerState
                )
                
                // Invisible touch region at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.BottomCenter)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    // Click: restore default (60 seconds)
                                    HapticFeedback.haptic(context)
                                    updateLapDuration(60.seconds)
                                    // Update picker position
                                    val index = workTimeValues.indexOf(60.seconds)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            workPickerState.scrollToOption(index)
                                        }
                                    }
                                },
                                onLongPress = {
                                    // Long press: 5 minutes
                                    HapticFeedback.haptic(context)
                                    updateLapDuration(5.minutes)
                                    // Update picker position
                                    val index = workTimeValues.indexOf(5.minutes)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            workPickerState.scrollToOption(index)
                                        }
                                    }
                                }
                            )
                        }
                )
            }
            
            // Column 3: Rest duration picker with invisible touch region
            Box(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
            ) {
                TimePicker(
                    initialDuration = uiState.timerState.restDuration,
                    onTimeChange = updateRestDuration,
                    includeZero = true,  // Include 0 for rest periods
                    pickerState = restPickerState
                )
                
                // Invisible touch region at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.BottomCenter)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    // Click: restore default (0 seconds)
                                    HapticFeedback.haptic(context)
                                    updateRestDuration(0.seconds)
                                    // Update picker position to 0 seconds
                                    val index = restTimeValues.indexOf(0.seconds)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            restPickerState.scrollToOption(index)
                                        }
                                    }
                                },
                                onLongPress = {
                                    // Long press: 5 minutes
                                    HapticFeedback.haptic(context)
                                    updateRestDuration(5.minutes)
                                    // Update picker position
                                    val index = restTimeValues.indexOf(5.minutes)
                                    if (index >= 0) {
                                        coroutineScope.launch {
                                            restPickerState.scrollToOption(index)
                                        }
                                    }
                                }
                            )
                        }
                )
            }
        }
    }
}