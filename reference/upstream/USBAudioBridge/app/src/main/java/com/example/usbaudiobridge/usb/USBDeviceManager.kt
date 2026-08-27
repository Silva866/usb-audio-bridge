package com.example.usbaudiobridge.usb

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbManager
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class USBDeviceManager(private val context: Context) {
    
    companion object {
        private const val TAG = "USBDeviceManager"
        private const val ACTION_USB_PERMISSION = "com.example.usbaudiobridge.USB_PERMISSION"
        
        // VD-F9 Device identifiers
        private const val VD_F9_VENDOR_ID = 1235
        private const val VD_F9_PRODUCT_ID = 3
    }
    
    private val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    private var usbDeviceConnection: UsbDeviceConnection? = null
    private var currentDevice: UsbDevice? = null
    
    private val _deviceState = MutableStateFlow<USBDeviceState>(USBDeviceState.Disconnected)
    val deviceState: StateFlow<USBDeviceState> = _deviceState.asStateFlow()
    
    private val _connectedDevice = MutableStateFlow<UsbDevice?>(null)
    val connectedDevice: StateFlow<UsbDevice?> = _connectedDevice.asStateFlow()
    
    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                    device?.let { handleDeviceAttached(it) }
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                    device?.let { handleDeviceDetached(it) }
                }
                ACTION_USB_PERMISSION -> {
                    synchronized(this) {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            device?.let { connectToDevice(it) }
                        } else {
                            Log.d(TAG, "Permission denied for device $device")
                            _deviceState.value = USBDeviceState.PermissionDenied
                        }
                    }
                }
            }
        }
    }
    
    fun initialize() {
        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            addAction(ACTION_USB_PERMISSION)
        }
        context.registerReceiver(usbReceiver, filter)
        
        // Check for already connected devices
        scanForDevices()
    }
    
    fun cleanup() {
        try {
            context.unregisterReceiver(usbReceiver)
        } catch (e: Exception) {
            Log.e(TAG, "Error unregistering receiver", e)
        }
        disconnect()
    }
    
    fun scanForDevices() {
        val deviceList = usbManager.deviceList
        Log.d(TAG, "Scanning for USB devices. Found ${deviceList.size} devices")
        
        for ((_, device) in deviceList) {
            Log.d(TAG, "Device: ${device.deviceName}, VID: ${device.vendorId}, PID: ${device.productId}")
            if (isVDF9Device(device)) {
                Log.d(TAG, "Found VD-F9 device!")
                handleDeviceAttached(device)
                return
            }
        }
        
        _deviceState.value = USBDeviceState.Disconnected
        _connectedDevice.value = null
    }
    
    private fun isVDF9Device(device: UsbDevice): Boolean {
        return device.vendorId == VD_F9_VENDOR_ID && device.productId == VD_F9_PRODUCT_ID
    }
    
    private fun handleDeviceAttached(device: UsbDevice) {
        if (isVDF9Device(device)) {
            Log.d(TAG, "VD-F9 device attached")
            _deviceState.value = USBDeviceState.Detected
            _connectedDevice.value = device
            
            if (usbManager.hasPermission(device)) {
                connectToDevice(device)
            } else {
                requestPermission(device)
            }
        }
    }
    
    private fun handleDeviceDetached(device: UsbDevice) {
        if (device == currentDevice) {
            Log.d(TAG, "VD-F9 device detached")
            disconnect()
            _deviceState.value = USBDeviceState.Disconnected
            _connectedDevice.value = null
        }
    }
    
    private fun requestPermission(device: UsbDevice) {
        Log.d(TAG, "Requesting permission for device")
        _deviceState.value = USBDeviceState.RequestingPermission
        
        val permissionIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(ACTION_USB_PERMISSION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        usbManager.requestPermission(device, permissionIntent)
    }
    
    private fun connectToDevice(device: UsbDevice) {
        try {
            Log.d(TAG, "Connecting to device")
            _deviceState.value = USBDeviceState.Connecting
            
            val connection = usbManager.openDevice(device)
            if (connection != null) {
                usbDeviceConnection = connection
                currentDevice = device
                _deviceState.value = USBDeviceState.Connected
                Log.d(TAG, "Successfully connected to VD-F9 device")
                
                // Initialize audio interfaces
                initializeAudioInterfaces(device, connection)
            } else {
                Log.e(TAG, "Failed to open device connection")
                _deviceState.value = USBDeviceState.ConnectionFailed
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error connecting to device", e)
            _deviceState.value = USBDeviceState.ConnectionFailed
        }
    }
    
    private fun initializeAudioInterfaces(device: UsbDevice, connection: UsbDeviceConnection) {
        try {
            Log.d(TAG, "Initializing audio interfaces")
            
            // Claim audio interface
            val audioInterface = findAudioInterface(device)
            if (audioInterface != null) {
                val claimed = connection.claimInterface(audioInterface, true)
                if (claimed) {
                    Log.d(TAG, "Successfully claimed audio interface")
                    _deviceState.value = USBDeviceState.Ready
                } else {
                    Log.e(TAG, "Failed to claim audio interface")
                    _deviceState.value = USBDeviceState.ConnectionFailed
                }
            } else {
                Log.e(TAG, "No audio interface found")
                _deviceState.value = USBDeviceState.ConnectionFailed
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing audio interfaces", e)
            _deviceState.value = USBDeviceState.ConnectionFailed
        }
    }
    
    private fun findAudioInterface(device: UsbDevice): android.hardware.usb.UsbInterface? {
        for (i in 0 until device.interfaceCount) {
            val usbInterface = device.getInterface(i)
            // USB Audio Class 1.0 interface class is 1, subclass 2 for audio streaming
            if (usbInterface.interfaceClass == 1 && usbInterface.interfaceSubclass == 2) {
                return usbInterface
            }
        }
        return null
    }
    
    fun disconnect() {
        usbDeviceConnection?.close()
        usbDeviceConnection = null
        currentDevice = null
        _deviceState.value = USBDeviceState.Disconnected
    }
    
    fun getConnection(): UsbDeviceConnection? = usbDeviceConnection
    fun getCurrentDevice(): UsbDevice? = currentDevice
}

sealed class USBDeviceState {
    object Disconnected : USBDeviceState()
    object Detected : USBDeviceState()
    object RequestingPermission : USBDeviceState()
    object PermissionDenied : USBDeviceState()
    object Connecting : USBDeviceState()
    object Connected : USBDeviceState()
    object Ready : USBDeviceState()
    object ConnectionFailed : USBDeviceState()
}

