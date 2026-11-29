package com.alexdoe.wearinterval.ui.components

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
// Using default colors with clean architecture
import com.alexdoe.wearinterval.utils.HapticFeedback
import com.alexdoe.wearinterval.utils.TimeFormatter
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/**
 * Picker for selecting timer duration
 */
@Composable
fun TimePicker(
    initialDuration: Duration,
    onTimeChange: (Duration) -> Unit,
    modifier: Modifier = Modifier,
    includeZero: Boolean = false,  // For rest periods  
    pickerState: PickerState? = null  // Optional external picker state
) {
    val context = LocalContext.current
    
    // Default colors
    val textColor = Color.White
    val innerColor = Color(0xFF66BB6A)
    
    val timeValues = remember { generateTimeValues(includeZero) }
    val initialIndex = timeValues.indexOfFirst { it >= initialDuration }.takeIf { it >= 0 } 
        ?: timeValues.indexOf(60.seconds)
    
    val timePickerState = pickerState ?: rememberPickerState(
        initialNumberOfOptions = timeValues.size,
        initiallySelectedOption = initialIndex,
        repeatItems = false
    )
    
    // Haptic feedback on change
    var previousSelection by remember { mutableStateOf(initialIndex) }
    
    LaunchedEffect(timePickerState.selectedOption) {
        val newTime = timeValues.getOrNull(timePickerState.selectedOption) ?: 60.seconds
        Log.d("TimePicker", "Selection changed: option=${timePickerState.selectedOption}, time=$newTime, calling onTimeChange")
        onTimeChange(newTime)
        
        // Haptic feedback on change
        if (timePickerState.selectedOption != previousSelection) {
            HapticFeedback.lightHaptic(context)
            previousSelection = timePickerState.selectedOption
        }
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        Picker(
            state = timePickerState,
            modifier = Modifier.fillMaxSize(),
            contentDescription = "Time",
            flingBehavior = PickerDefaults.flingBehavior(state = timePickerState),
            gradientRatio = 0.3f,
            userScrollEnabled = true
        ) { option ->
            val duration = timeValues.getOrNull(option) ?: 60.seconds
            Text(
                text = TimeFormatter.formatTimeForPicker(duration),
                color = if (option == timePickerState.selectedOption) innerColor else textColor,
                fontSize = if (option == timePickerState.selectedOption) 18.sp else 14.sp
            )
        }
    }
}

/**
 * Generate time values with variable increments
 */
fun generateTimeValues(includeZero: Boolean): List<Duration> {
    val values = mutableListOf<Duration>()
    
    // Start with 0 only for rest periods
    if (includeZero) {
        values.add(0.milliseconds)
    }
    
    // 0.25-1s: increment by 0.25s
    values.add(250.milliseconds)
    values.add(500.milliseconds)
    values.add(750.milliseconds)
    
    // 1-10s: increment by 1s
    var currentMs = 1000L
    while (currentMs <= 10000) {
        values.add(currentMs.milliseconds)
        currentMs += 1000
    }
    
    // 10-60s: increment by 5s
    currentMs = 15000
    while (currentMs <= 60000) {
        values.add(currentMs.milliseconds)
        currentMs += 5000
    }
    
    // 1:00 to 2:00 with 1:15 and 1:45
    values.add(75000.milliseconds)  // 1:15
    values.add(90000.milliseconds)  // 1:30
    values.add(105000.milliseconds) // 1:45
    values.add(120000.milliseconds) // 2:00
    
    // 2:30-5m: increment by 30s
    currentMs = 150000
    while (currentMs <= 300000) {
        values.add(currentMs.milliseconds)
        currentMs += 30000
    }
    
    // 5-15m: increment by 1m
    currentMs = 360000
    while (currentMs <= 900000) {
        values.add(currentMs.milliseconds)
        currentMs += 60000
    }
    
    // 15m-1h: increment by 5m
    currentMs = 1200000
    while (currentMs <= 3600000) {
        values.add(currentMs.milliseconds)
        currentMs += 300000
    }
    
    // 1h-3h: increment by 15m
    currentMs = 4500000
    while (currentMs <= 10800000) {
        values.add(currentMs.milliseconds)
        currentMs += 900000
    }
    
    // 3h-24h: increment by 1h
    currentMs = 14400000
    while (currentMs <= 86400000) {
        values.add(currentMs.milliseconds)
        currentMs += 3600000
    }
    
    return values
}