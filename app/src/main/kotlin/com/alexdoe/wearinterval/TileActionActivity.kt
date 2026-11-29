package com.alexdoe.wearinterval

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class TileActionActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Send broadcast based on action and finish immediately
        val action = intent.getStringExtra("action") ?: "toggle_play_pause"
        
        val broadcastIntent = when (action) {
            "stop" -> Intent("com.alexdoe.wearinterval.STOP_TIMER")
            else -> Intent("com.alexdoe.wearinterval.TOGGLE_TIMER")
        }
        
        sendBroadcast(broadcastIntent)
        finish()
    }
}