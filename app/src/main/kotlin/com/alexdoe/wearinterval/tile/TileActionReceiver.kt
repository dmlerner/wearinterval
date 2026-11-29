package com.alexdoe.wearinterval.tile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.alexdoe.wearinterval.MainActivity

class TileActionReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            "com.alexdoe.wearinterval.TOGGLE_TIMER" -> {
                handleToggleTimer(context)
            }
            "com.alexdoe.wearinterval.STOP_TIMER" -> {
                handleStopTimer(context)
            }
        }
    }
    
    private fun handleToggleTimer(context: Context) {
        // Open the main activity and let the ViewModel handle the timer logic
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("from_tile", true)
            putExtra("tile_action", "toggle")
        }
        context.startActivity(mainIntent)
    }
    
    private fun handleStopTimer(context: Context) {
        // Open the main activity and let the ViewModel handle the timer logic
        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("from_tile", true)
            putExtra("tile_action", "stop")
        }
        context.startActivity(mainIntent)
    }
}