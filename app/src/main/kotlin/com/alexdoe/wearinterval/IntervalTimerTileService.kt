package com.alexdoe.wearinterval

import android.content.Context
import android.util.Log
import androidx.wear.protolayout.LayoutElementBuilders.*
import androidx.wear.protolayout.DimensionBuilders.*
import androidx.wear.protolayout.ColorBuilders.argb
import androidx.wear.protolayout.ModifiersBuilders.*
import androidx.wear.protolayout.ActionBuilders.*
import android.net.Uri
import android.content.Intent

import androidx.wear.protolayout.TimelineBuilders.Timeline
import androidx.wear.protolayout.TimelineBuilders.TimelineEntry
import androidx.wear.protolayout.ResourceBuilders
import androidx.wear.tiles.RequestBuilders.ResourcesRequest
import androidx.wear.tiles.RequestBuilders.TileRequest
import androidx.wear.tiles.TileBuilders.Tile
import androidx.wear.tiles.TileService
import androidx.wear.tiles.EventBuilders
import com.alexdoe.wearinterval.data.HistoryManager
import com.alexdoe.wearinterval.data.Setting
import com.alexdoe.wearinterval.tile.TileUpdater
import com.alexdoe.wearinterval.di.AppModule
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

import kotlinx.coroutines.cancel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val RESOURCES_VERSION = "2"
private const val TAG = "IntervalTimerTile"

const val EXTRA_LAPS = "extra_laps"
const val EXTRA_DURATION_MS = "extra_duration_ms"
const val EXTRA_REST_DURATION_MS = "extra_rest_duration_ms"
const val EXTRA_SETTINGS_DATA = "extra_settings_data"

class IntervalTimerTileService : TileService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var updateJob: Job? = null

    override fun onTileRequest(requestParams: TileRequest): ListenableFuture<Tile> {
        Log.d(TAG, "onTileRequest called")

        handleHistoryItemClick(requestParams)
        val tileState = getCurrentTileState()
        
        if (tileState.isRunning && !tileState.isPaused) {
            startPeriodicUpdates()
        }

        return buildTileResponse(tileState)
    }

    private fun handleHistoryItemClick(requestParams: TileRequest) {
        val clickedId = requestParams.currentState.lastClickableId
        val selectedSetting = findSelectedSetting(clickedId)
        
        selectedSetting?.let { setting ->
            launchAppWithSettings(setting)
        }
    }

    private fun findSelectedSetting(clickedId: String?): Setting? {
        if (clickedId == null) return null
        
        val historyManager = HistoryManager(this)
        val history = historyManager.getHistory()
        
        val idSuffix = clickedId.substringAfter("history_item_")
        val targetNumericId = idSuffix.toIntOrNull()
        
        return if (targetNumericId != null && targetNumericId < history.size) {
            history[targetNumericId]
        } else null
    }

    private fun launchAppWithSettings(setting: Setting) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            data = Uri.parse(
                "wearinterval://com.alexdoe.wearinterval/settings?" +
                        "laps=${setting.laps}&" +
                        "duration=${setting.duration.inWholeMilliseconds}&" +
                        "restDuration=${setting.restDuration.inWholeMilliseconds}"
            )
        }
        startActivity(intent)
    }

    private fun getCurrentTileState(): com.alexdoe.wearinterval.tile.TileState {
        val appContainer = AppModule.getContainer(this)
        val timerUseCase = appContainer.provideTimerUseCase()
        val timerState = timerUseCase.timerState.value
        
        return com.alexdoe.wearinterval.tile.TileState(
            isRunning = timerState.isRunning,
            isPaused = timerState.isPaused,
            timeRemaining = timerState.timeRemaining,
            currentLap = timerState.currentLap,
            totalLaps = timerState.totalLaps,
            isRest = timerState.isResting,
            lapDuration = timerState.lapDuration,
            restDuration = timerState.restDuration
        )
    }

    private fun buildTileResponse(tileState: com.alexdoe.wearinterval.tile.TileState): ListenableFuture<Tile> {
        return Futures.immediateFuture(
            Tile.Builder()
                .setResourcesVersion(RESOURCES_VERSION)
                .setTileTimeline(
                    Timeline.Builder()
                        .addTimelineEntry(
                            TimelineEntry.Builder()
                                .setLayout(
                                    Layout.Builder()
                                        .setRoot(createTileLayout(this, tileState))
                                        .build()
                                )
                                .build()
                        )
                        .build()
                )
                .setFreshnessIntervalMillis(if (tileState.isRunning && !tileState.isPaused) 1000 else 0)
                .build()
        )
    }

    override fun onTileResourcesRequest(requestParams: ResourcesRequest): ListenableFuture<ResourceBuilders.Resources> {
        return Futures.immediateFuture(
            ResourceBuilders.Resources.Builder()
                .setVersion(RESOURCES_VERSION)
                .build()
        )
    }

    override fun onTileEnterEvent(requestParams: EventBuilders.TileEnterEvent) {
        super.onTileEnterEvent(requestParams)
        val state = TileUpdater.readState(this)
        if (state.isRunning && !state.isPaused) {
            startPeriodicUpdates()
        }
    }

    override fun onTileLeaveEvent(requestParams: EventBuilders.TileLeaveEvent) {
        super.onTileLeaveEvent(requestParams)
        stopPeriodicUpdates()
    }

    private fun startPeriodicUpdates() {
        stopPeriodicUpdates()
        updateJob = serviceScope.launch {
            while (isActive) {
                delay(1000) // Update every second
                getUpdater(this@IntervalTimerTileService)
                    .requestUpdate(IntervalTimerTileService::class.java)
            }
        }
    }

    private fun stopPeriodicUpdates() {
        updateJob?.cancel()
        updateJob = null
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun createTileLayout(context: Context, state: com.alexdoe.wearinterval.tile.TileState): LayoutElement {
        Log.d(TAG, "createTileLayout called")
        return Box.Builder()
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF000000.toInt()))
                            .setCorner(
                                Corner.Builder()
                                    .setRadius(dp(24f))
                                    .build()
                            )
                            .build()
                    )
                    .setPadding(
                        Padding.Builder()
                            .setAll(dp(12f))
                            .build()
                    )
                    .setClickable(
                        Clickable.Builder()
                            .setOnClick(
                                LaunchAction.Builder()
                                    .setAndroidActivity(
                                        AndroidActivity.Builder()
                                            .setClassName(MainActivity::class.java.name)
                                            .setPackageName(context.packageName)
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .setWidth(expand())
            .setHeight(expand())
            .addContent(
                if (state.isRunning || state.isPaused) {
                    createRunningLayout(context, state)
                } else {
                    createStoppedLayout(context)
                }
            )
            .build()
    }

    private fun createRunningLayout(context: Context, state: com.alexdoe.wearinterval.tile.TileState): LayoutElement {
        val progress = calculateProgress(state)

        return Column.Builder()
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .addContent(createControlButtons(context))
            .addContent(createProgressBar(progress))
            .build()
    }

    // Removed formatLapText - no text on quick settings

    private fun calculateProgress(state: com.alexdoe.wearinterval.tile.TileState): Int {
        return if (state.isRest) {
            if (state.restDuration.inWholeMilliseconds > 0) {
                ((state.restDuration - state.timeRemaining).inWholeMilliseconds * 100 /
                        state.restDuration.inWholeMilliseconds).toInt()
            } else 0
        } else {
            if (state.lapDuration.inWholeMilliseconds > 0) {
                ((state.lapDuration - state.timeRemaining).inWholeMilliseconds * 100 /
                        state.lapDuration.inWholeMilliseconds).toInt()
            } else 0
        }
    }

    // Removed createTimerRow - no longer needed

    // Removed createTimeDisplay - no text on quick settings

    private fun createControlButtons(context: Context): LayoutElement {
        return Row.Builder()
            .addContent(
                createActionButton(
                    context
                )
            )
            .addContent(
                Spacer.Builder()
                    .setWidth(dp(8f))
                    .build()
            )
            .addContent(
                createActionButton(
                    context
                )
            )
            .build()
    }

    // Removed createLapInfo - no text on quick settings

    private fun createStoppedLayout(context: Context): LayoutElement {
        Log.d(TAG, "createStoppedLayout called")
        val historyManager = HistoryManager(context)
        val history = historyManager.getHistory()
        Log.d(TAG, "History size: ${history.size}")

        return Column.Builder()
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .addContent(
                if (history.isEmpty()) {
                    Text.Builder()
                        .setText("No recent sets.")
                        .setFontStyle(
                            FontStyle.Builder()
                                .setColor(argb(0xFFBBBBBB.toInt()))
                                .setSize(sp(14f))
                                .build()
                        )
                        .build()
                } else {
                    create2x2Grid(history.take(4))
                }
            )
            .build()
    }

    private fun create2x2Grid(items: List<Setting>): LayoutElement {
        return Column.Builder()
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .setModifiers(
                Modifiers.Builder()
                    .setPadding(
                        Padding.Builder()
                            .setAll(dp(4f))
                            .build()
                    )
                    .build()
            )
            .addContent(
                // First row
                Row.Builder()
                    .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                    .apply {
                        // Top left item (index 0)
                        if (items.size > 0) {
                            addContent(createGridItem(items[0], 0))
                        } else {
                            addContent(createEmptyGridItem())
                        }
                        
                        addContent(
                            Spacer.Builder()
                                .setWidth(dp(6f))
                                .build()
                        )
                        
                        // Top right item (index 1)  
                        if (items.size > 1) {
                            addContent(createGridItem(items[1], 1))
                        } else {
                            addContent(createEmptyGridItem())
                        }
                    }
                    .build()
            )
            .addContent(
                Spacer.Builder()
                    .setHeight(dp(6f))
                    .build()
            )
            .addContent(
                // Second row
                Row.Builder()
                    .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
                    .apply {
                        // Bottom left item (index 2)
                        if (items.size > 2) {
                            addContent(createGridItem(items[2], 2))
                        } else {
                            addContent(createEmptyGridItem())
                        }
                        
                        addContent(
                            Spacer.Builder()
                                .setWidth(dp(6f))
                                .build()
                        )
                        
                        // Bottom right item (index 3)
                        if (items.size > 3) {
                            addContent(createGridItem(items[3], 3))
                        } else {
                            addContent(createEmptyGridItem())
                        }
                    }
                    .build()
            )
            .build()
    }

    private fun createGridItem(setting: Setting, index: Int): LayoutElement {
        return Box.Builder()
            .setWidth(dp(62f))  // Half tile width minus spacing
            .setHeight(dp(35f)) // Taller for better touch target
            .setModifiers(
                Modifiers.Builder()
                    .setClickable(
                        Clickable.Builder()
                            .setId("history_item_${index}")
                            .setOnClick(LoadAction.Builder().build())
                            .build()
                    )
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF222222.toInt()))
                            .setCorner(
                                Corner.Builder()
                                    .setRadius(dp(8f))
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            .addContent(
                Text.Builder()
                    .setText(formatSetting(setting))
                    .setFontStyle(
                        FontStyle.Builder()
                            .setColor(argb(0xFFBBBBBB.toInt()))
                            .setSize(sp(12f)) // Slightly smaller to fit in grid
                            .build()
                    )
                    .build()
            )
            .build()
    }

    private fun createEmptyGridItem(): LayoutElement {
        return Box.Builder()
            .setWidth(dp(62f))
            .setHeight(dp(35f))
            .build()
    }

    private fun formatSetting(setting: Setting): String {
        val lapsStr = if (setting.laps > 1) "${setting.laps} x " else ""
        val durationStr = formatTimeForTile(setting.duration)
        val restStr = if (setting.restDuration > 0.seconds) " + ${formatTimeForTile(setting.restDuration)}" else ""
        return "$lapsStr$durationStr$restStr"
    }
    
    private fun formatTimeForTile(duration: Duration): String {
        val totalSeconds = duration.inWholeSeconds
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return if (minutes > 0) {
            "%d:%02d".format(minutes, seconds)
        } else {
            "${seconds}s"
        }
    }

    private fun createActionButton(
        context: Context
    ): LayoutElement {
        return Box.Builder()
            .setWidth(dp(36f))
            .setHeight(dp(36f))
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF333333.toInt()))
                            .setCorner(
                                Corner.Builder()
                                    .setRadius(dp(18f))
                                    .build()
                            )
                            .build()
                    )
                    .setClickable(
                        Clickable.Builder()
                            .setOnClick(
                                LaunchAction.Builder()
                                    .setAndroidActivity(
                                        AndroidActivity.Builder()
                                            .setClassName(MainActivity::class.java.name)
                                            .setPackageName(context.packageName)
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .setVerticalAlignment(VERTICAL_ALIGN_CENTER)
            .setHorizontalAlignment(HORIZONTAL_ALIGN_CENTER)
            // No text content - buttons only for quick settings
            .build()
    }

    private fun createProgressBar(progressPercent: Int): LayoutElement {
        val barWidth = 100
        val filledWidth = (barWidth * progressPercent / 100).coerceIn(0, barWidth)

        return Box.Builder()
            .setWidth(dp(barWidth.toFloat()))
            .setHeight(dp(4f))
            .setModifiers(
                Modifiers.Builder()
                    .setBackground(
                        Background.Builder()
                            .setColor(argb(0xFF333333.toInt()))
                            .setCorner(
                                Corner.Builder()
                                    .setRadius(dp(2f))
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .addContent(
                Box.Builder()
                    .setWidth(dp(filledWidth.toFloat()))
                    .setHeight(dp(4f))
                    .setModifiers(
                        Modifiers.Builder()
                            .setBackground(
                                Background.Builder()
                                    .setColor(argb(0xFF4CAF50.toInt()))
                                    .setCorner(
                                        Corner.Builder()
                                            .setRadius(dp(2f))
                                            .build()
                                    )
                                    .build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()
    }

    // Removed formatTime - no text on quick settings

    override fun onTileAddEvent(requestParams: EventBuilders.TileAddEvent) {
        super.onTileAddEvent(requestParams)
        Log.d(TAG, "onTileAddEvent called")
    }

    override fun onTileRemoveEvent(requestParams: EventBuilders.TileRemoveEvent) {
        super.onTileRemoveEvent(requestParams)
        stopPeriodicUpdates()
    }
}