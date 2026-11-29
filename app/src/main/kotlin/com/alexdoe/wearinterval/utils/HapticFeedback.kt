package com.alexdoe.wearinterval.utils

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator

object HapticFeedback {
    fun haptic(context: Context, durationMs: Long = 10) {
        val vibrator = context.getSystemService(Vibrator::class.java)
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
    }
    
    fun lightHaptic(context: Context) {
        haptic(context, 5)
    }
    
    fun strongHaptic(context: Context) {
        haptic(context, 20)
    }
}