package com.alexdoe.wearinterval.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

/**
 * WearInterval app theme
 */
@Composable
fun WearIntervalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = Colors(
            primary = Color.Green,
            onPrimary = Color.Black,
            surface = Color.Black,
            onSurface = Color.White
        ),
        content = content
    )
}