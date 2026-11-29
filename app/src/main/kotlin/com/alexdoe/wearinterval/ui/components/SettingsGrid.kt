package com.alexdoe.wearinterval.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.wear.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexdoe.wearinterval.data.Setting
import kotlin.time.Duration.Companion.seconds

/**
 * Reusable settings grid component extracted from tile service
 */
@Composable
fun SettingsGrid(
    settings: List<Setting>,
    onSettingClick: (Setting) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(4.dp)
    ) {
        if (settings.isEmpty()) {
            Text(
                text = "No recent sets.",
                color = Color.Gray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        } else {
            Create2x2Grid(
                settings = settings.take(4),
                onSettingClick = onSettingClick
            )
        }
    }
}

@Composable
private fun Create2x2Grid(
    settings: List<Setting>,
    onSettingClick: (Setting) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // First row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (settings.isNotEmpty()) {
                SettingGridItem(
                    setting = settings[0],
                    onClick = { onSettingClick(settings[0]) }
                )
            } else {
                EmptyGridItem()
            }
            
            if (settings.size > 1) {
                SettingGridItem(
                    setting = settings[1],
                    onClick = { onSettingClick(settings[1]) }
                )
            } else {
                EmptyGridItem()
            }
        }
        
        // Second row
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (settings.size > 2) {
                SettingGridItem(
                    setting = settings[2],
                    onClick = { onSettingClick(settings[2]) }
                )
            } else {
                EmptyGridItem()
            }
            
            if (settings.size > 3) {
                SettingGridItem(
                    setting = settings[3],
                    onClick = { onSettingClick(settings[3]) }
                )
            } else {
                EmptyGridItem()
            }
        }
    }
}

@Composable
private fun SettingGridItem(
    setting: Setting,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(width = 62.dp, height = 35.dp)
            .background(
                color = Color(0xFF222222),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = formatSetting(setting),
            color = Color(0xFFBBBBBB),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun EmptyGridItem() {
    Box(
        modifier = Modifier.size(width = 62.dp, height = 35.dp)
    )
}

private fun formatSetting(setting: Setting): String {
    val lapsStr = if (setting.laps > 1) "${setting.laps} x " else ""
    val durationStr = formatTime(setting.duration)
    val restStr = if (setting.restDuration > 0.seconds) " + ${formatTime(setting.restDuration)}" else ""
    return "$lapsStr$durationStr$restStr"
}

private fun formatTime(duration: kotlin.time.Duration): String {
    val totalSeconds = duration.inWholeSeconds
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60

    return if (minutes > 0) {
        "%d:%02d".format(minutes, seconds)
    } else {
        "${seconds}s"
    }
}