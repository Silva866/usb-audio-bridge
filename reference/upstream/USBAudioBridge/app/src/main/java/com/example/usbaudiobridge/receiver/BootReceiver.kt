package com.example.usbaudiobridge.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.usbaudiobridge.service.AudioRoutingService
import com.example.usbaudiobridge.worker.AudioRoutingWorker

class BootReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "BootReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Boot receiver triggered: ${intent.action}")
        
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                handleBootCompleted(context)
            }
        }
    }
    
    private fun handleBootCompleted(context: Context) {
        try {
            // Schedule periodic work for monitoring
            AudioRoutingWorker.schedulePeriodicWork(context)
            
            // Check if auto-start is enabled and start service if needed
            // In a real implementation, you'd check shared preferences here
            val autoStartEnabled = getAutoStartPreference(context)
            
            if (autoStartEnabled) {
                val serviceIntent = Intent(context, AudioRoutingService::class.java).apply {
                    action = AudioRoutingService.ACTION_START_ROUTING
                }
                
                try {
                    context.startForegroundService(serviceIntent)
                    Log.d(TAG, "Audio routing service started on boot")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start service on boot", e)
                }
            }
            
            Log.d(TAG, "Boot receiver completed successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error in boot receiver", e)
        }
    }
    
    private fun getAutoStartPreference(context: Context): Boolean {
        // Get auto-start preference from SharedPreferences
        val prefs = context.getSharedPreferences("usb_audio_bridge_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("auto_start_on_boot", false)
    }
}

