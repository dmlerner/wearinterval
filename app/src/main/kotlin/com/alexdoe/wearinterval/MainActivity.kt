package com.alexdoe.wearinterval

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.TimeText
import kotlinx.coroutines.launch
import com.alexdoe.wearinterval.ui.screens.MainScreen
import com.alexdoe.wearinterval.ui.screens.SettingsScreen
import com.alexdoe.wearinterval.ui.screens.SoundConfigScreen
import com.alexdoe.wearinterval.ui.screens.TimeConfigScreen
import com.alexdoe.wearinterval.ui.theme.WearIntervalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Switch from splash theme to main theme
        setTheme(R.style.Theme_WearInterval)
        super.onCreate(savedInstanceState)
        
        // Keep screen on
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        val uri = intent.data
        val initialLaps = uri?.getQueryParameter("laps")?.toIntOrNull() ?: -1
        val initialDurationMs = uri?.getQueryParameter("duration")?.toLongOrNull() ?: -1L
        val initialRestDurationMs = uri?.getQueryParameter("restDuration")?.toLongOrNull() ?: -1L

        setContent {
            WearIntervalTheme {
                WearApp(initialLaps, initialDurationMs, initialRestDurationMs)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WearApp(initialLaps: Int, initialDurationMs: Long, initialRestDurationMs: Long) {
    val pagerState = rememberPagerState(
        initialPage = 1,  // Start on Main screen (Settings=0, Main=1, Time=2, Sound=3)
        pageCount = { 4 }  // Settings, Main, Time Config, Sound Config
    )
    val coroutineScope = rememberCoroutineScope()
    
    // Track current page and when we return to main screen (page 1) to trigger recomposition
    val currentPage by remember { derivedStateOf { pagerState.currentPage } }
    var mainScreenKey by remember { mutableStateOf(0) }
    var hasLeftMainScreen by remember { mutableStateOf(false) }
    
    // Increment key when returning to main screen (but not on initial load)
    LaunchedEffect(currentPage) {
        if (currentPage == 1 && hasLeftMainScreen) {
            mainScreenKey++
        } else if (currentPage != 1) {
            hasLeftMainScreen = true
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            when (page) {
                0 -> SettingsScreen(
                    onNavigateToMain = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(1) // Navigate to main screen (page 1)
                        }
                    }
                )
                1 -> MainScreen(initialLaps = initialLaps, initialDurationMs = initialDurationMs, initialRestDurationMs = initialRestDurationMs) // Clean MVVM - no key needed
                2 -> TimeConfigScreen(initialLaps = initialLaps, initialDurationMs = initialDurationMs, initialRestDurationMs = initialRestDurationMs)
                3 -> SoundConfigScreen()
            }
        }
        
        // Add TimeText as an overlay
        TimeText(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .padding(horizontal = 4.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}