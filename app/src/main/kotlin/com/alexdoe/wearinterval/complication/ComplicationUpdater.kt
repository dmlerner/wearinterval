package com.alexdoe.wearinterval.complication

import android.content.ComponentName
import android.content.Context
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceUpdateRequester

/**
 * Asks the system to redraw the complication. State is owned by the
 * shared TimerUseCase (read by WearIntervalComplicationService on demand);
 * this class only signals "go re-render now."
 */
class ComplicationUpdater(context: Context) {

    private val updateRequester = ComplicationDataSourceUpdateRequester.create(
        context,
        ComponentName(context, com.alexdoe.wearinterval.WearIntervalComplicationService::class.java)
    )

    fun requestUpdate() {
        updateRequester.requestUpdateAll()
    }
}
