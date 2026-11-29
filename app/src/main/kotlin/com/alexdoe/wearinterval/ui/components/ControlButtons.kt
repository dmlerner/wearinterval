package com.alexdoe.wearinterval.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon

/**
 * Control buttons for the timer (Play/Pause and Stop)
 */
@Composable
fun ControlButtons(
    isRunning: Boolean,
    isPaused: Boolean,
    onPlayPauseClick: () -> Unit,
    onStopClick: () -> Unit,
    playPauseColor: Color = Color.Green,
    stopColor: Color = Color.Red,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Stop button
        Button(
            onClick = onStopClick,
            modifier = Modifier.size(56.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = stopColor
            ),
            enabled = isRunning
        ) {
            Icon(
                imageVector = Icons.Filled.Stop,
                contentDescription = "Stop",
                tint = Color.White
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Play/Pause button
        Button(
            onClick = onPlayPauseClick,
            modifier = Modifier.size(56.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = when {
                    !isRunning -> playPauseColor
                    isPaused -> playPauseColor
                    else -> Color.Yellow
                }
            )
        ) {
            Icon(
                imageVector = if (isRunning && !isPaused) {
                    Icons.Filled.Pause
                } else {
                    Icons.Filled.PlayArrow
                },
                contentDescription = if (isRunning && !isPaused) "Pause" else "Play",
                tint = Color.Black
            )
        }
    }
}