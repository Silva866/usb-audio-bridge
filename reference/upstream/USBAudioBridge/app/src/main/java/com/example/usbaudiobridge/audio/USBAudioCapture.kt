package com.example.usbaudiobridge.audio

import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer

class USBAudioCapture {
    
    companion object {
        private const val TAG = "USBAudioCapture"
        private const val SAMPLE_RATE = 44100
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_STEREO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BUFFER_SIZE_MULTIPLIER = 4
    }
    
    private var usbDevice: UsbDevice? = null
    private var usbConnection: UsbDeviceConnection? = null
    private var audioInterface: UsbInterface? = null
    private var inputEndpoint: UsbEndpoint? = null
    
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    
    private val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT) * BUFFER_SIZE_MULTIPLIER
    
    private var captureJob: Job? = null
    private var isCapturing = false
    
    private val _captureState = MutableStateFlow<AudioCaptureState>(AudioCaptureState.Stopped)
    val captureState: StateFlow<AudioCaptureState> = _captureState.asStateFlow()
    
    private val _audioLevels = MutableStateFlow<AudioLevels>(AudioLevels(0f, 0f))
    val audioLevels: StateFlow<AudioLevels> = _audioLevels.asStateFlow()
    
    fun initialize(device: UsbDevice, connection: UsbDeviceConnection): Boolean {
        try {
            usbDevice = device
            usbConnection = connection
            
            // Find audio streaming interface
            audioInterface = findAudioStreamingInterface(device)
            if (audioInterface == null) {
                Log.e(TAG, "No audio streaming interface found")
                return false
            }
            
            // Find input endpoint
            inputEndpoint = findInputEndpoint(audioInterface!!)
            if (inputEndpoint == null) {
                Log.e(TAG, "No input endpoint found")
                return false
            }
            
            Log.d(TAG, "USB Audio interface initialized successfully")
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing USB audio", e)
            return false
        }
    }
    
    private fun findAudioStreamingInterface(device: UsbDevice): UsbInterface? {
        for (i in 0 until device.interfaceCount) {
            val usbInterface = device.getInterface(i)
            // USB Audio Class 1.0: interface class 1, subclass 2 for audio streaming
            if (usbInterface.interfaceClass == 1 && usbInterface.interfaceSubclass == 2) {
                return usbInterface
            }
        }
        return null
    }
    
    private fun findInputEndpoint(usbInterface: UsbInterface): UsbEndpoint? {
        for (i in 0 until usbInterface.endpointCount) {
            val endpoint = usbInterface.getEndpoint(i)
            // Look for isochronous input endpoint
            if (endpoint.type == android.hardware.usb.UsbConstants.USB_ENDPOINT_XFER_ISOC &&
                endpoint.direction == android.hardware.usb.UsbConstants.USB_DIR_IN) {
                return endpoint
            }
        }
        return null
    }
    
    fun startCapture(): Boolean {
        if (isCapturing) {
            Log.w(TAG, "Capture already in progress")
            return true
        }
        
        try {
            _captureState.value = AudioCaptureState.Starting
            
            // Initialize AudioRecord for capturing from USB (if possible)
            // Note: Direct USB audio capture might require custom implementation
            // For now, we'll use AudioRecord as a placeholder
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
            
            // Initialize AudioTrack for playback/routing
            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_STEREO,
                AUDIO_FORMAT,
                bufferSize,
                AudioTrack.MODE_STREAM
            )
            
            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord initialization failed")
                _captureState.value = AudioCaptureState.Error("AudioRecord initialization failed")
                return false
            }
            
            if (audioTrack?.state != AudioTrack.STATE_INITIALIZED) {
                Log.e(TAG, "AudioTrack initialization failed")
                _captureState.value = AudioCaptureState.Error("AudioTrack initialization failed")
                return false
            }
            
            audioRecord?.startRecording()
            audioTrack?.play()
            
            isCapturing = true
            _captureState.value = AudioCaptureState.Capturing
            
            // Start capture loop
            captureJob = CoroutineScope(Dispatchers.IO).launch {
                captureLoop()
            }
            
            Log.d(TAG, "Audio capture started successfully")
            return true
            
        } catch (e: Exception) {
            Log.e(TAG, "Error starting capture", e)
            _captureState.value = AudioCaptureState.Error("Failed to start capture: ${e.message}")
            return false
        }
    }
    
    private suspend fun captureLoop() {
        val buffer = ByteArray(bufferSize)
        
        while (isCapturing && !Thread.currentThread().isInterrupted) {
            try {
                // Read from USB device (placeholder - actual implementation would read from USB endpoint)
                val bytesRead = readFromUSBDevice(buffer)
                
                if (bytesRead > 0) {
                    // Process audio data
                    processAudioData(buffer, bytesRead)
                    
                    // Route to output (placeholder)
                    routeAudioData(buffer, bytesRead)
                    
                    // Calculate audio levels for UI
                    calculateAudioLevels(buffer, bytesRead)
                }
                
                // Small delay to prevent excessive CPU usage
                delay(1)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error in capture loop", e)
                if (isCapturing) {
                    _captureState.value = AudioCaptureState.Error("Capture error: ${e.message}")
                }
                break
            }
        }
    }
    
    private fun readFromUSBDevice(buffer: ByteArray): Int {
        // Placeholder implementation
        // In a real implementation, this would read from the USB endpoint
        // using usbConnection?.bulkTransfer() or similar methods
        
        // For now, we'll use AudioRecord as a fallback
        return audioRecord?.read(buffer, 0, buffer.size) ?: 0
    }
    
    private fun processAudioData(buffer: ByteArray, bytesRead: Int) {
        // Process stereo audio data (L/R channels)
        // Apply any necessary audio processing here
        // For VD-F9: 16-bit stereo at 44.1kHz
    }
    
    private fun routeAudioData(buffer: ByteArray, bytesRead: Int) {
        // Route audio to system input or other applications
        // This is a complex operation that might require root access or special APIs
        
        // For demonstration, we'll write to AudioTrack
        audioTrack?.write(buffer, 0, bytesRead)
    }
    
    private fun calculateAudioLevels(buffer: ByteArray, bytesRead: Int) {
        if (bytesRead < 4) return
        
        var leftSum = 0.0
        var rightSum = 0.0
        val sampleCount = bytesRead / 4 // 16-bit stereo = 4 bytes per sample pair
        
        for (i in 0 until bytesRead step 4) {
            // Extract 16-bit samples (little-endian)
            val leftSample = ((buffer[i + 1].toInt() shl 8) or (buffer[i].toInt() and 0xFF)).toShort()
            val rightSample = ((buffer[i + 3].toInt() shl 8) or (buffer[i + 2].toInt() and 0xFF)).toShort()
            
            leftSum += kotlin.math.abs(leftSample.toDouble())
            rightSum += kotlin.math.abs(rightSample.toDouble())
        }
        
        val leftLevel = (leftSum / sampleCount / 32768.0).toFloat()
        val rightLevel = (rightSum / sampleCount / 32768.0).toFloat()
        
        _audioLevels.value = AudioLevels(leftLevel, rightLevel)
    }
    
    fun stopCapture() {
        if (!isCapturing) return
        
        isCapturing = false
        _captureState.value = AudioCaptureState.Stopping
        
        captureJob?.cancel()
        captureJob = null
        
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
            
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
            
            _captureState.value = AudioCaptureState.Stopped
            _audioLevels.value = AudioLevels(0f, 0f)
            
            Log.d(TAG, "Audio capture stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping capture", e)
        }
    }
    
    fun cleanup() {
        stopCapture()
        usbDevice = null
        usbConnection = null
        audioInterface = null
        inputEndpoint = null
    }
}

sealed class AudioCaptureState {
    object Stopped : AudioCaptureState()
    object Starting : AudioCaptureState()
    object Capturing : AudioCaptureState()
    object Stopping : AudioCaptureState()
    data class Error(val message: String) : AudioCaptureState()
}

data class AudioLevels(
    val left: Float,
    val right: Float
)

