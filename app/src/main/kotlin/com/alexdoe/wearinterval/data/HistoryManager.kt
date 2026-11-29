package com.alexdoe.wearinterval.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class Setting(val laps: Int, val duration: Duration, val restDuration: Duration)

class HistoryManager(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("WearIntervalHistory", Context.MODE_PRIVATE)

    private val _historyFlow = MutableStateFlow(getHistory())

    companion object {
        private const val KEY_HISTORY = "history"
    }

    fun getHistory(): List<Setting> {
        val historyString = sharedPreferences.getString(KEY_HISTORY, null) ?: return emptyList()
        return historyString.split(";").mapNotNull { settingString ->
            val parts = settingString.split(",")
            if (parts.size == 3) {
                try {
                    Setting(
                        laps = parts[0].toInt(),
                        duration = parts[1].toLong().milliseconds,
                        restDuration = parts[2].toLong().milliseconds
                    )
                } catch (e: NumberFormatException) {
                    null
                }
            } else {
                null
            }
        }
    }

    fun addToHistory(setting: Setting) {
        val history = getHistory().toMutableList()
        history.removeAll { it == setting }
        history.add(0, setting)
        val newHistory = history.take(4)
        val historyString = newHistory.joinToString(";") {
            "${it.laps},${it.duration.inWholeMilliseconds},${it.restDuration.inWholeMilliseconds}"
        }
        sharedPreferences.edit().putString(KEY_HISTORY, historyString).apply()
        _historyFlow.value = newHistory
    }

    fun addSetting(setting: Setting) = addToHistory(setting)

    fun getHistoryFlow(): Flow<List<Setting>> = _historyFlow.asStateFlow()

    fun clearHistory() {
        sharedPreferences.edit().remove(KEY_HISTORY).apply()
        _historyFlow.value = emptyList()
    }
}
