package com.example.usbaudiobridge.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.util.Log
import com.example.usbaudiobridge.service.AudioRoutingService

class USBReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "USBReceiver"
        
        // VD-F9 Device identifiers
        private const val VD_F9_VENDOR_ID = 1235
        private const val VD_F9_PRODUCT_ID = 3
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "USB receiver triggered: ${intent.action}")
        
        when (intent.action) {
            UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                device?.let { handleDeviceAttached(context, it) }
            }
            UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                device?.let { handleDeviceDetached(context, it) }
            }
        }
    }
    
    private fun handleDeviceAttached(context: Context, device: UsbDevice) {
        Log.d(TAG, "USB device attached: ${device.deviceName}, VID: ${device.vendorId}, PID: ${device.productId}")
        
        if (isVDF9Device(device)) {
            Log.d(TAG, "VD-F9 device detected!")
            
            // Check if auto-start is enabled
            val autoStartEnabled = getAutoStartPreference(context)
            
            if (autoStartEnabled) {
                // Start the audio routing service
                val serviceIntent = Intent(context, AudioRoutingService::class.java).apply {
                    action = AudioRoutingService.ACTION_START_ROUTING
                }
                
                try {
                    context.startForegroundService(serviceIntent)
                    Log.d(TAG, "Audio routing service started due to VD-F9 attachment")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start service on device attachment", e)
                }
            }
        }
    }
    
    private fun handleDeviceDetached(context: Context, device: UsbDevice) {
        Log.d(TAG, "USB device detached: ${device.deviceName}, VID: ${device.vendorId}, PID: ${device.productId}")
        
        if (isVDF9Device(device)) {
            Log.d(TAG, "VD-F9 device detached!")
            
            // Stop the audio routing service
            val serviceIntent = Intent(context, AudioRoutingService::class.java).apply {
                action = AudioRoutingService.ACTION_STOP_ROUTING
            }
            
            try {
                context.startService(serviceIntent)
                Log.d(TAG, "Audio routing service stopped due to VD-F9 detachment")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to stop service on device detachment", e)
            }
        }
    }
    
    private fun isVDF9Device(device: UsbDevice): Boolean {
        return device.vendorId == VD_F9_VENDOR_ID && device.productId == VD_F9_PRODUCT_ID
    }
    
    private fun getAutoStartPreference(context: Context): Boolean {
        val prefs = context.getSharedPreferences("usb_audio_bridge_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean("auto_start_on_connect", true) // Default to true
    }
}

