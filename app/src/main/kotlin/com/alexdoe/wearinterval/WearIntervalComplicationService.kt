package com.alexdoe.wearinterval

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.*
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import androidx.wear.watchface.complications.datasource.SuspendingComplicationDataSourceService
import com.alexdoe.wearinterval.di.AppModule
import com.alexdoe.wearinterval.domain.TimerUseCase
import com.alexdoe.wearinterval.timer.TimerState
import kotlinx.coroutines.flow.first
import kotlin.time.Duration

class WearIntervalComplicationService : SuspendingComplicationDataSourceService() {

    private lateinit var timerUseCase: TimerUseCase
    private lateinit var timerState: TimerState

    override fun onCreate() {
        super.onCreate()
        // Must share the app-wide TimerUseCase instance — its _timerState
        // StateFlow is only written by TimerManager in the main process.
        // A locally-constructed TimerUseCase would always read the default state.
        timerUseCase = AppModule.getContainer(this).provideTimerUseCase()
        timerState = TimerState()
    }
    
    override fun onComplicationActivated(
        complicationInstanceId: Int,
        type: ComplicationType
    ) {
        // Start listening for timer updates when complication is added
    }
    
    override fun onComplicationDeactivated(complicationInstanceId: Int) {
        // Stop listening when complication is removed
    }
    
    override suspend fun onComplicationRequest(request: ComplicationRequest): ComplicationData {
        // Get current timer state from the use case
        timerState = timerUseCase.timerState.first()
        val currentConfig = timerUseCase.getCurrentConfiguration()
        
        val isRunning = timerState.isRunning
        val timeRemaining = timerState.timeRemaining
        val currentLap = timerState.currentLap
        val totalLaps = timerState.totalLaps
        val isRest = timerState.isResting
        val lapDuration = timerState.lapDuration
        
        // Create pending intent to open app
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return when (request.complicationType) {
            ComplicationType.SHORT_TEXT -> createShortTextComplication(
                isRunning, timeRemaining, currentLap, totalLaps, isRest, openAppPendingIntent
            )
            ComplicationType.LONG_TEXT -> createLongTextComplication(
                isRunning, timeRemaining, currentLap, totalLaps, isRest, currentConfig, openAppPendingIntent
            )
            ComplicationType.RANGED_VALUE -> createRangedValueComplication(
                isRunning, timeRemaining, currentLap, totalLaps, isRest, lapDuration, openAppPendingIntent
            )
            ComplicationType.MONOCHROMATIC_IMAGE -> createMonochromaticImageComplication(
                isRunning, openAppPendingIntent
            )
            ComplicationType.SMALL_IMAGE -> createSmallImageComplication(
                isRunning, openAppPendingIntent
            )
            else -> NoDataComplicationData()
        }
    }
    
    override fun getPreviewData(type: ComplicationType): ComplicationData {
        // Preview data for watch face picker
        val previewIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        
        return when (type) {
            ComplicationType.SHORT_TEXT -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("45s").build(),
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setTitle(PlainComplicationText.Builder("3/20").build())
                .setTapAction(previewIntent)
                .build()
                
            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("45s - Lap 3/20").build(),
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setTapAction(previewIntent)
                .build()
                
            ComplicationType.RANGED_VALUE -> RangedValueComplicationData.Builder(
                value = 15f,
                min = 0f,
                max = 60f,
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setText(PlainComplicationText.Builder("45s").build())
                .setTitle(PlainComplicationText.Builder("Lap 3/20").build())
                .setTapAction(previewIntent)
                .build()
                
            else -> NoDataComplicationData()
        }
    }
    
    private fun createShortTextComplication(
        isRunning: Boolean,
        timeRemaining: Duration,
        currentLap: Int,
        totalLaps: Int,
        isRest: Boolean,
        tapAction: PendingIntent
    ): ComplicationData {
        return if (isRunning) {
            val timeText = formatTime(timeRemaining)
            val lapText = if (totalLaps >= 999) "$currentLap" else "$currentLap/$totalLaps"
            
            ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder(if (isRest) "R:$timeText" else timeText).build(),
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setTitle(PlainComplicationText.Builder(lapText).build())
                .setTapAction(tapAction)
                .build()
        } else {
            ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("Ready").build(),
                contentDescription = PlainComplicationText.Builder("Timer ready").build()
            )
                .setTapAction(tapAction)
                .build()
        }
    }
    
    private fun createLongTextComplication(
        isRunning: Boolean,
        timeRemaining: Duration,
        currentLap: Int,
        totalLaps: Int,
        isRest: Boolean,
        currentConfig: com.alexdoe.wearinterval.domain.TimerConfiguration,
        tapAction: PendingIntent
    ): ComplicationData {
        return if (isRunning) {
            val timeText = formatTime(timeRemaining)
            val lapText = if (totalLaps >= 999) "Lap $currentLap" else "Lap $currentLap/$totalLaps"
            val prefix = if (isRest) "Rest: " else ""
            
            LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("$prefix$timeText - $lapText").build(),
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setTapAction(tapAction)
                .build()
        } else {
            val duration = currentConfig.lapDuration
            val laps = currentConfig.laps
            val configText = "${formatTime(duration)} × ${if (laps >= 999) "∞" else laps}"
            
            LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder(configText).build(),
                contentDescription = PlainComplicationText.Builder("Timer configuration").build()
            )
                .setTitle(PlainComplicationText.Builder("Ready").build())
                .setTapAction(tapAction)
                .build()
        }
    }
    
    private fun createRangedValueComplication(
        isRunning: Boolean,
        timeRemaining: Duration,
        currentLap: Int,
        totalLaps: Int,
        isRest: Boolean,
        lapDuration: Duration,
        tapAction: PendingIntent
    ): ComplicationData {
        return if (isRunning) {
            val maxValue = if (isRest) {
                timerState.restDuration.inWholeSeconds.toFloat()
            } else {
                lapDuration.inWholeSeconds.toFloat()
            }
            val currentValue = timeRemaining.inWholeSeconds.toFloat()
            
            // For visual progress, we want the bar to fill up as time progresses
            // So we invert the value
            val progressValue = maxValue - currentValue
            
            val timeText = formatTime(timeRemaining)
            val lapText = if (totalLaps >= 999) "Lap $currentLap" else "Lap $currentLap/$totalLaps"
            
            RangedValueComplicationData.Builder(
                value = progressValue,
                min = 0f,
                max = maxValue,
                contentDescription = PlainComplicationText.Builder("Timer").build()
            )
                .setText(PlainComplicationText.Builder(if (isRest) "Rest: $timeText" else timeText).build())
                .setTitle(PlainComplicationText.Builder(lapText).build())
                .setTapAction(tapAction)
                .build()
        } else {
            // When idle, show empty progress
            RangedValueComplicationData.Builder(
                value = 0f,
                min = 0f,
                max = 100f,
                contentDescription = PlainComplicationText.Builder("Timer ready").build()
            )
                .setText(PlainComplicationText.Builder("Ready").build())
                .setTapAction(tapAction)
                .build()
        }
    }
    
    private fun createMonochromaticImageComplication(
        isRunning: Boolean,
        tapAction: PendingIntent
    ): ComplicationData {
        val icon = if (isRunning) {
            Icon.createWithResource(this, android.R.drawable.ic_media_pause)
        } else {
            Icon.createWithResource(this, android.R.drawable.ic_media_play)
        }
        
        return MonochromaticImageComplicationData.Builder(
            monochromaticImage = MonochromaticImage.Builder(icon).build(),
            contentDescription = PlainComplicationText.Builder(
                if (isRunning) "Running" else "Ready"
            ).build()
        )
            .setTapAction(tapAction)
            .build()
    }
    
    private fun createSmallImageComplication(
        isRunning: Boolean,
        tapAction: PendingIntent
    ): ComplicationData {
        val icon = if (isRunning) {
            Icon.createWithResource(this, android.R.drawable.ic_media_pause)
        } else {
            Icon.createWithResource(this, android.R.drawable.ic_media_play)
        }
        
        return SmallImageComplicationData.Builder(
            smallImage = SmallImage.Builder(icon, SmallImageType.ICON).build(),
            contentDescription = PlainComplicationText.Builder(
                if (isRunning) "Running" else "Ready"
            ).build()
        )
            .setTapAction(tapAction)
            .build()
    }
    
    private fun formatTime(duration: Duration): String {
        val totalSeconds = duration.inWholeSeconds
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        
        return if (minutes > 0) {
            "%d:%02d".format(minutes, seconds)
        } else {
            "$seconds"
        }
    }
}