package com.alexdoe.wearinterval.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Text
import com.alexdoe.wearinterval.utils.TimeFormatter
import kotlin.time.Duration

/**
 * Displays the timer time and lap information
 */
@Composable
fun TimerDisplay(
    timeRemaining: Duration,
    lapDuration: Duration,
    currentLap: Int,
    totalLaps: Int,
    isRunning: Boolean,
    isResting: Boolean = false,
    textColor: Color = Color.White,
    accentColor: Color = Color.Green,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Lap counter or REST indicator
        Text(
            text = when {
                isResting -> "REST"
                totalLaps >= 999 -> if (!isRunning && currentLap == 0) "1" else "$currentLap"
                !isRunning && currentLap == 0 -> "1/$totalLaps"
                else -> "$currentLap/$totalLaps"
            },
            color = if (isResting) Color.Yellow else textColor,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Time display
        Text(
            text = TimeFormatter.formatDisplayTime(timeRemaining, lapDuration),
            color = accentColor,
            fontSize = 40.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 12.dp)
        )
    }
}