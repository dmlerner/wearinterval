package com.alexdoe.wearinterval.timer

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import com.alexdoe.wearinterval.data.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Manages all notification types for the interval timer:
 * - Vibration
 * - Sound/Beep
 * - Flash (visual notification)
 */
class NotificationManager(
    private val context: Context,
    private val preferencesManager: PreferencesManager
) {
    private val notificationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val vibrator = context.getSystemService(Vibrator::class.java)
    private var alarmTimer: CountDownTimer? = null
    
    // Flash state management
    var isFlashing = false
        private set
    
    var isAlarmActive = false
        private set
    
    /**
     * Play a single notification (vibrate, beep, and/or flash)
     * @param isContinuous If true, plays continuous pattern for manual mode
     * @param onFlashUpdate Callback to update flash UI state
     */
    fun playNotification(
        isContinuous: Boolean = false,
        onFlashUpdate: (Boolean) -> Unit = {}
    ) {
        val vibrateEnabled = preferencesManager.vibrateEnabled
        val beepEnabled = preferencesManager.beepEnabled
        val flashEnabled = preferencesManager.flashEnabled
        
        // Handle flash
        if (!isContinuous && flashEnabled) {
            notificationScope.launch {
                isFlashing = true
                onFlashUpdate(true)
                delay(500)
                isFlashing = false
                onFlashUpdate(false)
            }
        }
        
        // Handle vibration
        if (vibrateEnabled && vibrator.hasVibrator()) {
            if (isContinuous) {
                val pattern = longArrayOf(0, 500, 500) // vibrate 500ms, pause 500ms, repeat
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0)) // 0 = repeat from start
            } else {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            }
        }
        
        // Handle beep
        if (beepEnabled) {
            playBeep(if (isContinuous) 1000 else 200)
        }
    }
    
    /**
     * Play triple notification for workout completion
     * @param onFlashUpdate Callback to update flash UI state
     */
    fun playTripleNotification(onFlashUpdate: (Boolean) -> Unit = {}) {
        val vibrateEnabled = preferencesManager.vibrateEnabled
        val beepEnabled = preferencesManager.beepEnabled
        val flashEnabled = preferencesManager.flashEnabled
        
        // Triple flash effect
        if (flashEnabled) {
            notificationScope.launch {
                repeat(3) {
                    isFlashing = true
                    onFlashUpdate(true)
                    delay(100)
                    isFlashing = false
                    onFlashUpdate(false)
                    delay(300)
                }
            }
        }
        
        // Triple vibration
        if (vibrateEnabled && vibrator.hasVibrator()) {
            val pattern = longArrayOf(0, 400, 200, 400, 200, 400)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
        
        // Triple beep
        if (beepEnabled) {
            playTripleBeep()
        }
    }
    
    /**
     * Start continuous alarm for manual mode
     * @param onFlashUpdate Callback to update flash UI state
     */
    fun startContinuousAlarm(onFlashUpdate: (Boolean) -> Unit = {}) {
        isAlarmActive = true
        
        // Start continuous flash if enabled
        if (preferencesManager.flashEnabled) {
            notificationScope.launch {
                while (isAlarmActive) {
                    isFlashing = true
                    onFlashUpdate(true)
                    delay(500)
                    isFlashing = false
                    onFlashUpdate(false)
                    delay(500)
                }
            }
        }
        
        // Start continuous notifications
        alarmTimer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                if (isAlarmActive) {
                    playNotification(true, onFlashUpdate)
                }
            }
            override fun onFinish() {}
        }.start()
    }
    
    /**
     * Stop all active alarms and notifications
     */
    fun stopAlarm() {
        isAlarmActive = false
        alarmTimer?.cancel()
        alarmTimer = null
        vibrator.cancel()
        isFlashing = false
    }
    
    /**
     * Play a single beep sound
     */
    private fun playBeep(durationMs: Int) {
        try {
            val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, durationMs)
            Handler(Looper.getMainLooper()).postDelayed({
                toneGen.release()
            }, durationMs + 50L)
        } catch (e: Exception) {
            // Fallback to notification stream
            try {
                val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, durationMs)
                Handler(Looper.getMainLooper()).postDelayed({
                    toneGen.release()
                }, durationMs + 50L)
            } catch (e2: Exception) {
                // Silent fail if audio not available
            }
        }
    }
    
    /**
     * Play three distinct beeps for completion
     */
    private fun playTripleBeep() {
        try {
            val handler = Handler(Looper.getMainLooper())
            
            // First beep
            val toneGen1 = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneGen1.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 250)
            handler.postDelayed({ toneGen1.release() }, 300)
            
            // Second beep
            handler.postDelayed({
                val toneGen2 = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                toneGen2.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 250)
                handler.postDelayed({ toneGen2.release() }, 300)
            }, 450)
            
            // Third beep
            handler.postDelayed({
                val toneGen3 = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                toneGen3.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 250)
                handler.postDelayed({ toneGen3.release() }, 300)
            }, 900)
        } catch (e: Exception) {
            // Silent fail if audio not available
        }
    }
}