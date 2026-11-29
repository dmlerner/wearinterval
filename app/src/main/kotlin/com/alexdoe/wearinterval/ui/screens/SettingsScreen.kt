package com.alexdoe.wearinterval.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.wear.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexdoe.wearinterval.data.HistoryManager
// Using clean MVVM architecture
import com.alexdoe.wearinterval.data.Setting
import com.alexdoe.wearinterval.domain.TimerConfiguration
import com.alexdoe.wearinterval.ui.components.SettingsGrid
import com.alexdoe.wearinterval.ui.viewmodel.TimerEvent
import com.alexdoe.wearinterval.ui.viewmodel.TimerViewModel
import com.alexdoe.wearinterval.utils.HapticFeedback
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alexdoe.wearinterval.di.AppModule

/**
 * Settings screen showing timer history and quick configuration options
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onNavigateToMain: () -> Unit = {}
) {
    val context = LocalContext.current
    val historyManager = remember { HistoryManager(context) }
    val appContainer = AppModule.getContainer(context)
    
    val timerViewModel: TimerViewModel = viewModel(
        factory = appContainer.getTimerViewModelFactory()
    )
    
    // Get history
    val history = historyManager.getHistory()
    
    // Default colors
    val backgroundColor = Color.Black
    val textColor = Color.White
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Recent Settings Grid - just the four buttons
            SettingsGrid(
                settings = history,
                onSettingClick = { setting ->
                    HapticFeedback.haptic(context)
                    loadSetting(setting, timerViewModel)
                    onNavigateToMain() // Navigate to main screen after loading setting
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Instructions
            Text(
                text = "Swipe right to return to timer",
                color = textColor.copy(alpha = 0.5f),
                fontSize = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun loadSetting(
    setting: Setting,
    timerViewModel: TimerViewModel
) {
    // Update timer configuration through ViewModel (clean architecture)
    val config = TimerConfiguration(
        laps = setting.laps,
        lapDuration = setting.duration,
        restDuration = setting.restDuration
    )
    
    timerViewModel.handleEvent(TimerEvent.Initialize(config))
}