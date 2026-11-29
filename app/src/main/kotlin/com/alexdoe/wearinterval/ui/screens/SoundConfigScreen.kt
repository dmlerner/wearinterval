package com.alexdoe.wearinterval.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.Icon
// TODO: implement notification settings via ViewModel
import com.alexdoe.wearinterval.utils.HapticFeedback

@Composable
fun SoundConfigScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    // Default colors and settings - TODO: implement via ViewModel
    val innerColor = Color(0xFF66BB6A)
    val backgroundColor = Color.Black
    
    // Default notification settings - TODO: get from ViewModel
    var vibrateEnabled by remember { mutableStateOf(true) }
    var beepEnabled by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var autoMode by remember { mutableStateOf(true) }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // 2x2 grid of notification toggles
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Top row: Vibrate and Sound
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Vibrate toggle
                    Button(
                        onClick = { 
                            HapticFeedback.haptic(context)
                            vibrateEnabled = !vibrateEnabled
                            // TODO: Update via ViewModel
                        },
                        modifier = Modifier.size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (vibrateEnabled) innerColor else Color.DarkGray
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Vibration,
                            contentDescription = "Vibrate",
                            tint = if (vibrateEnabled) Color.Black else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    // Sound toggle
                    Button(
                        onClick = { 
                            HapticFeedback.haptic(context)
                            beepEnabled = !beepEnabled
                            // TODO: Update via ViewModel
                        },
                        modifier = Modifier.size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (beepEnabled) innerColor else Color.DarkGray
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Sound",
                            tint = if (beepEnabled) Color.Black else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                // Bottom row: Flash and Auto/Manual
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Flash toggle
                    Button(
                        onClick = { 
                            HapticFeedback.haptic(context)
                            flashEnabled = !flashEnabled
                            // TODO: Update via ViewModel
                        },
                        modifier = Modifier.size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (flashEnabled) innerColor else Color.DarkGray
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FlashOn,
                            contentDescription = "Flash",
                            tint = if (flashEnabled) Color.Black else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    
                    // Auto/Manual mode toggle
                    Button(
                        onClick = { 
                            HapticFeedback.haptic(context)
                            autoMode = !autoMode
                            // TODO: Update via ViewModel
                        },
                        modifier = Modifier.size(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = if (autoMode) innerColor else Color.Blue
                        )
                    ) {
                        Icon(
                            imageVector = if (autoMode) Icons.Filled.Autorenew else Icons.Filled.PanTool,
                            contentDescription = if (autoMode) "Auto" else "Manual",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}