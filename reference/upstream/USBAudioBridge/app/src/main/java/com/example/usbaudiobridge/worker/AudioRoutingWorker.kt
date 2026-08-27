package com.example.usbaudiobridge.worker

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.*
import com.example.usbaudiobridge.service.AudioRoutingService
import java.util.concurrent.TimeUnit

class AudioRoutingWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        private const val TAG = "AudioRoutingWorker"
        const val WORK_NAME = "audio_routing_monitor"
        
        fun schedulePeriodicWork(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .setRequiresBatteryNotLow(false)
                .setRequiresCharging(false)
                .setRequiresDeviceIdle(false)
                .setRequiresStorageNotLow(false)
                .build()
            
            val periodicWorkRequest = PeriodicWorkRequestBuilder<AudioRoutingWorker>(
                15, TimeUnit.MINUTES // Check every 15 minutes
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.LINEAR,
                    PeriodicWorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodicWorkRequest
            )
            
            Log.d(TAG, "Periodic work scheduled")
        }
        
        fun cancelWork(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
            Log.d(TAG, "Periodic work cancelled")
        }
    }
    
    override suspend fun doWork(): Result {
        return try {
            Log.d(TAG, "AudioRoutingWorker executing")
            
            // Check if the service should be running
            val shouldServiceRun = checkIfServiceShouldRun()
            
            if (shouldServiceRun) {
                startAudioRoutingService()
            }
            
            Log.d(TAG, "AudioRoutingWorker completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "AudioRoutingWorker failed", e)
            Result.retry()
        }
    }
    
    private fun checkIfServiceShouldRun(): Boolean {
        // Check various conditions to determine if the service should be running
        // - USB device connected
        // - Auto-start enabled
        // - User preferences
        // - Battery level
        // etc.
        
        // For now, we'll implement basic logic
        // In a real implementation, you'd check shared preferences and device state
        
        return true // Placeholder
    }
    
    private fun startAudioRoutingService() {
        val intent = Intent(applicationContext, AudioRoutingService::class.java).apply {
            action = AudioRoutingService.ACTION_START_ROUTING
        }
        
        try {
            applicationContext.startForegroundService(intent)
            Log.d(TAG, "Audio routing service started via worker")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start audio routing service", e)
        }
    }
}

