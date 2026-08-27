package com.example.usbaudiobridge.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.usbaudiobridge.MainActivity
import com.example.usbaudiobridge.R
import com.example.usbaudiobridge.audio.AudioRouter
import com.example.usbaudiobridge.audio.AudioInputSource
import com.example.usbaudiobridge.usb.USBDeviceManager
import com.example.usbaudiobridge.usb.USBDeviceState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AudioRoutingService : Service() {
    
    companion object {
        private const val TAG = "AudioRoutingService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "audio_routing_channel"
        
        const val ACTION_START_ROUTING = "com.example.usbaudiobridge.START_ROUTING"
        const val ACTION_STOP_ROUTING = "com.example.usbaudiobridge.STOP_ROUTING"
        const val ACTION_TOGGLE_ROUTING = "com.example.usbaudiobridge.TOGGLE_ROUTING"
    }
    
    private val binder = AudioRoutingBinder()
    private var usbDeviceManager: USBDeviceManager? = null
    private var audioRouter: AudioRouter? = null
    
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    private val _serviceState = MutableStateFlow<ServiceState>(ServiceState.Stopped)
    val serviceState: StateFlow<ServiceState> = _serviceState.asStateFlow()
    
    private val _isAutoStartEnabled = MutableStateFlow(false)
    val isAutoStartEnabled: StateFlow<Boolean> = _isAutoStartEnabled.asStateFlow()
    
    inner class AudioRoutingBinder : Binder() {
        fun getService(): AudioRoutingService = this@AudioRoutingService
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "AudioRoutingService created")
        
        createNotificationChannel()
        
        // Initialize USB device manager
        usbDeviceManager = USBDeviceManager(this)
        usbDeviceManager?.initialize()
        
        // Initialize audio router
        audioRouter = AudioRouter(this)
        
        // Monitor USB device state for auto-start functionality
        serviceScope.launch {
            usbDeviceManager?.deviceState?.collect { deviceState ->
                handleUSBDeviceStateChange(deviceState)
            }
        }
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: ${intent?.action}")
        
        when (intent?.action) {
            ACTION_START_ROUTING -> startAudioRouting()
            ACTION_STOP_ROUTING -> stopAudioRouting()
            ACTION_TOGGLE_ROUTING -> toggleAudioRouting()
            else -> {
                // Default behavior: start as foreground service
                startForeground(NOTIFICATION_ID, createNotification())
            }
        }
        
        return START_STICKY // Restart service if killed
    }
    
    override fun onBind(intent: Intent): IBinder {
        return binder
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "AudioRoutingService destroyed")
        
        stopAudioRouting()
        usbDeviceManager?.cleanup()
        serviceScope.cancel()
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio Routing Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "USB Audio Bridge background service"
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val stopIntent = Intent(this, AudioRoutingService::class.java).apply {
            action = ACTION_STOP_ROUTING
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val toggleIntent = Intent(this, AudioRoutingService::class.java).apply {
            action = ACTION_TOGGLE_ROUTING
        }
        val togglePendingIntent = PendingIntent.getService(
            this, 2, toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val isRouting = _serviceState.value == ServiceState.Routing
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("USB Audio Bridge")
            .setContentText(
                when (_serviceState.value) {
                    ServiceState.Stopped -> "Service stopped"
                    ServiceState.Starting -> "Starting audio routing..."
                    ServiceState.Routing -> "Audio routing active"
                    ServiceState.Stopping -> "Stopping audio routing..."
                    is ServiceState.Error -> "Error: ${_serviceState.value.message}"
                }
            )
            .setSmallIcon(R.drawable.ic_launcher_foreground) // You'll need to add this icon
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_launcher_foreground,
                if (isRouting) "Stop" else "Start",
                togglePendingIntent
            )
            .addAction(
                R.drawable.ic_launcher_foreground,
                "Stop Service",
                stopPendingIntent
            )
            .setOngoing(true)
            .setAutoCancel(false)
            .build()
    }
    
    private fun updateNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }
    
    private fun handleUSBDeviceStateChange(deviceState: USBDeviceState) {
        Log.d(TAG, "USB device state changed: $deviceState")
        
        when (deviceState) {
            USBDeviceState.Ready -> {
                if (_isAutoStartEnabled.value && _serviceState.value == ServiceState.Stopped) {
                    Log.d(TAG, "Auto-starting audio routing")
                    startAudioRouting()
                }
            }
            USBDeviceState.Disconnected -> {
                if (_serviceState.value == ServiceState.Routing) {
                    Log.d(TAG, "USB device disconnected, stopping audio routing")
                    stopAudioRouting()
                }
            }
            else -> {
                // Handle other states if needed
            }
        }
    }
    
    fun startAudioRouting(): Boolean {
        if (_serviceState.value == ServiceState.Routing) {
            Log.w(TAG, "Audio routing already active")
            return true
        }
        
        Log.d(TAG, "Starting audio routing")
        _serviceState.value = ServiceState.Starting
        
        startForeground(NOTIFICATION_ID, createNotification())
        
        return try {
            val success = audioRouter?.startRouting(AudioInputSource.USB) ?: false
            if (success) {
                _serviceState.value = ServiceState.Routing
                Log.d(TAG, "Audio routing started successfully")
            } else {
                _serviceState.value = ServiceState.Error("Failed to start audio routing")
                Log.e(TAG, "Failed to start audio routing")
            }
            updateNotification()
            success
        } catch (e: Exception) {
            Log.e(TAG, "Error starting audio routing", e)
            _serviceState.value = ServiceState.Error("Error: ${e.message}")
            updateNotification()
            false
        }
    }
    
    fun stopAudioRouting() {
        if (_serviceState.value == ServiceState.Stopped) {
            Log.w(TAG, "Audio routing already stopped")
            return
        }
        
        Log.d(TAG, "Stopping audio routing")
        _serviceState.value = ServiceState.Stopping
        
        try {
            audioRouter?.stopRouting()
            _serviceState.value = ServiceState.Stopped
            Log.d(TAG, "Audio routing stopped successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping audio routing", e)
            _serviceState.value = ServiceState.Error("Error stopping: ${e.message}")
        }
        
        updateNotification()
        stopForeground(false) // Keep notification but remove foreground status
    }
    
    private fun toggleAudioRouting() {
        when (_serviceState.value) {
            ServiceState.Stopped -> startAudioRouting()
            ServiceState.Routing -> stopAudioRouting()
            else -> {
                Log.w(TAG, "Cannot toggle routing in current state: ${_serviceState.value}")
            }
        }
    }
    
    fun setAutoStartEnabled(enabled: Boolean) {
        _isAutoStartEnabled.value = enabled
        Log.d(TAG, "Auto-start enabled: $enabled")
    }
    
    fun scanForUSBDevices() {
        usbDeviceManager?.scanForDevices()
    }
    
    fun getUSBDeviceManager(): USBDeviceManager? = usbDeviceManager
    fun getAudioRouter(): AudioRouter? = audioRouter
}

sealed class ServiceState {
    object Stopped : ServiceState()
    object Starting : ServiceState()
    object Routing : ServiceState()
    object Stopping : ServiceState()
    data class Error(val message: String) : ServiceState()
}

