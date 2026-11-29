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
import kotlinx.coroutines.delay

/**
 * Picker for selecting number of laps
 */
@Composable
fun LapsPicker(
    initialLaps: Int,
    onLapsChange: (Int) -> Unit,
    pickerState: PickerState? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    // Default colors
    val textColor = Color.White
    val innerColor = Color(0xFF66BB6A)
    
    val lapValues = remember { generateLapValues() }
    val initialIndex = lapValues.indexOf(initialLaps).takeIf { it >= 0 } ?: 0
    val lapPickerState = pickerState ?: rememberPickerState(
        initialNumberOfOptions = lapValues.size,
        initiallySelectedOption = initialIndex,
        repeatItems = false
    )
    
    // Haptic feedback on change
    var previousSelection by remember { mutableStateOf((initialLaps - 1).coerceIn(0, lapValues.size - 1)) }
    
    LaunchedEffect(lapPickerState.selectedOption) {
        val newLaps = lapValues.getOrNull(lapPickerState.selectedOption) ?: 1
        Log.d("LapsPicker", "Selection changed: option=${lapPickerState.selectedOption}, laps=$newLaps, calling onLapsChange")
        onLapsChange(newLaps)
        
        // Haptic feedback on change
        if (lapPickerState.selectedOption != previousSelection) {
            HapticFeedback.lightHaptic(context)
            previousSelection = lapPickerState.selectedOption
        }
    }
    
    Box(modifier = modifier.fillMaxSize()) {
        Picker(
            state = lapPickerState,
            modifier = Modifier.fillMaxSize(),
            contentDescription = "Laps",
            flingBehavior = PickerDefaults.flingBehavior(state = lapPickerState),
            gradientRatio = 0.3f,
            userScrollEnabled = true
        ) { option ->
            val lapNum = lapValues.getOrNull(option) ?: 1
            Text(
                text = when (lapNum) {
                    999 -> "∞"
                    else -> lapNum.toString()
                },
                color = if (option == lapPickerState.selectedOption) innerColor else textColor,
                fontSize = if (option == lapPickerState.selectedOption) 18.sp else 14.sp
            )
        }
    }
}

/**
 * Generate lap values with better distribution
 * 1-10: all integers
 * 12, 15, 20, 25, 30, 40, 50, 60, 75, 100, 150, 200, 300, 500, 999 (∞)
 */
fun generateLapValues(): List<Int> {
    val values = mutableListOf<Int>()
    
    // 1-10: all integers
    for (i in 1..10) {
        values.add(i)
    }
    
    // Then space out
    values.add(12)
    values.add(15)
    values.add(20)
    values.add(25)
    values.add(30)
    values.add(40)
    values.add(50)
    values.add(60)
    values.add(75)
    values.add(100)
    values.add(150)
    values.add(200)
    values.add(300)
    values.add(500)
    values.add(999) // Infinity
    
    return values
}