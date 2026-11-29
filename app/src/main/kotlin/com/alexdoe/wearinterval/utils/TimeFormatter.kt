package com.alexdoe.wearinterval.utils

import kotlin.time.Duration
import kotlin.time.DurationUnit

object TimeFormatter {
    /**
     * Format time for the config picker - clean and minimal
     */
    fun formatTimeForPicker(duration: Duration): String {
        val totalSeconds = duration.toDouble(DurationUnit.SECONDS)
        val minutes = (totalSeconds / 60).toInt()
        val seconds = totalSeconds % 60
        
        return when {
            totalSeconds == 0.0 -> "0"
            totalSeconds == 0.25 -> "¼"
            totalSeconds == 0.5 -> "½"
            totalSeconds == 0.75 -> "¾"
            minutes >= 60 -> {
                val hours = minutes / 60
                val mins = minutes % 60
                if (mins == 0) "${hours}h" else "${hours}h${mins}"
            }
            minutes > 0 -> {
                val secs = seconds.toInt()
                if (secs == 0) "${minutes}m" else "%d:%02d".format(minutes, secs)
            }
            else -> seconds.toInt().toString()
        }
    }
    
    fun formatTime(duration: Duration): String {
        val totalSeconds = duration.toDouble(DurationUnit.SECONDS)
        val minutes = (totalSeconds / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()
        val tenths = ((totalSeconds % 1) * 10).toInt()
        
        return when {
            minutes > 0 -> {
                val showTenths = totalSeconds <= 15 && tenths > 0
                if (showTenths) {
                    "%d:%02d.%d".format(minutes, seconds, tenths)
                } else {
                    "%d:%02ds".format(minutes, seconds)
                }
            }
            totalSeconds <= 15 -> {
                if (tenths > 0) {
                    "%d.%d".format(seconds, tenths)
                } else {
                    "%d".format(seconds)
                }
            }
            else -> "%ds".format(seconds)
        }
    }
    
    fun formatDisplayTime(timeRemaining: Duration, lapDuration: Duration): String {
        val totalSeconds = timeRemaining.toDouble(DurationUnit.SECONDS)
        val minutes = (totalSeconds / 60).toInt()
        val seconds = (totalSeconds % 60).toInt()
        val tenths = ((totalSeconds % 1) * 10).toInt()
        
        return when {
            minutes > 0 -> {
                "%d:%02d".format(minutes, seconds)
            }
            lapDuration.toDouble(DurationUnit.SECONDS) <= 15 -> {
                if (tenths > 0 || totalSeconds < 10) {
                    "%.1f".format(totalSeconds)
                } else {
                    "%d".format(seconds)
                }
            }
            else -> "%d".format(seconds)
        }
    }
}