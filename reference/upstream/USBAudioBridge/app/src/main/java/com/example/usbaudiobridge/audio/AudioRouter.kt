package com.example.usbaudiobridge.audio

import android.content.Context
import android.media.*
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class AudioRouter(private val context: Context) {
    
    companion object {
        private const val TAG = "AudioRouter"
        private const val SAMPLE_RATE = 44100
        private const val CHANNEL_CONFIG_IN = AudioFormat.CHANNEL_IN_STEREO
        private const val CHANNEL_CONFIG_OUT = AudioFormat.CHANNEL_OUT_STEREO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val BUFFER_SIZE_MULTIPLIER = 4
    }
    
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var virtualAudioSource: VirtualAudioSource? = null
    
    private val bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG_IN, AUDIO_FORMAT) * BUFFER_SIZE_MULTIPLIER
    
    private var routingJob: Job? = null
    private var isRouting = false
    
    private val _routingState = MutableStateFlow<AudioRoutingState>(AudioRoutingState.Stopped)
    val routingState: StateFlow<AudioRoutingState> = _routingState.asStateFlow()
    
    private val _audioLevels = MutableStateFlow<AudioLevels>(AudioLevels(0f, 0f))
    val audioLevels: StateFlow<AudioLevels> = _audioLevels.asStateFlow()
    
    fun startRouting(inputSource: AudioInputSource = AudioInputSource.USB): Boolean {
        if (isRouting) {
            Log.w(TAG, "Audio routing already in progress")
            return true
        }
        
        try {
            _routingState.value = AudioRoutingState.Starting
            
            // Initialize audio components based on input source
            when (inputSource) {
                AudioInputSource.USB -> initializeUSBAudio()
                AudioInputSource.MICROPHONE -> initializeMicrophoneAudio()
            }
            
            if (audioRecord?.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord initialization failed")
                _routingState.value = AudioRoutingState.Error("AudioRecord initialization failed")
                return false
            }
            
            // Initialize virtual audio source for routing to other apps
            virtualAudioSource = VirtualAudioSource(context)
            if (!virtualAudioSource!!.initialize()) {
                Log.e(TAG, "Virtual audio source initialization failed")
                _routingState.value = AudioRoutingState.Error("Virtual audio source initialization failed")
                return false
            }
            
            audioRecord?.startRecording()
            
            isRouting = true
            _routingState.value = AudioRoutingState.Routing
            
            // Start routing loop
            routingJob = CoroutineScope(Dispatchers.IO).launch {
                routingLoop()
            }
            
            Log.d(TAG, "Audio routing started successfully")
            return true
            
        } catch (e: Exception) {
            Log.e(TAG, "Error starting audio routing", e)
            _routingState.value = AudioRoutingState.Error("Failed to start routing: ${e.message}")
            return false
        }
    }
    
    private fun initializeUSBAudio() {
        // For USB audio, we would ideally capture directly from the USB device
        // However, Android's AudioRecord doesn't directly support USB audio input
        // This is a limitation that would require custom native code or root access
        
        // As a workaround, we'll use the default audio input which might include USB
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.DEFAULT, // or UNPROCESSED for raw audio
            SAMPLE_RATE,
            CHANNEL_CONFIG_IN,
            AUDIO_FORMAT,
            bufferSize
        )
    }
    
    private fun initializeMicrophoneAudio() {
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG_IN,
            AUDIO_FORMAT,
            bufferSize
        )
    }
    
    private suspend fun routingLoop() {
        val buffer = ByteArray(bufferSize)
        
        while (isRouting && !Thread.currentThread().isInterrupted) {
            try {
                val bytesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
                
                if (bytesRead > 0) {
                    // Process stereo audio data
                    processAudioData(buffer, bytesRead)
                    
                    // Route to virtual audio source
                    virtualAudioSource?.writeAudioData(buffer, bytesRead)
                    
                    // Calculate audio levels for UI
                    calculateAudioLevels(buffer, bytesRead)
                }
                
                // Small delay to prevent excessive CPU usage
                delay(1)
                
            } catch (e: Exception) {
                Log.e(TAG, "Error in routing loop", e)
                if (isRouting) {
                    _routingState.value = AudioRoutingState.Error("Routing error: ${e.message}")
                }
                break
            }
        }
    }
    
    private fun processAudioData(buffer: ByteArray, bytesRead: Int) {
        // Apply any audio processing here
        // - Gain control
        // - Filtering
        // - Format conversion
        // - Channel separation/mixing
        
        // For VD-F9: Process 16-bit stereo audio at 44.1kHz
        // The buffer contains interleaved L/R samples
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
    
    fun stopRouting() {
        if (!isRouting) return
        
        isRouting = false
        _routingState.value = AudioRoutingState.Stopping
        
        routingJob?.cancel()
        routingJob = null
        
        try {
            audioRecord?.stop()
            audioRecord?.release()
            audioRecord = null
            
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
            
            virtualAudioSource?.cleanup()
            virtualAudioSource = null
            
            _routingState.value = AudioRoutingState.Stopped
            _audioLevels.value = AudioLevels(0f, 0f)
            
            Log.d(TAG, "Audio routing stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping routing", e)
        }
    }
    
    fun setInputGain(gain: Float) {
        // Apply gain to input signal
        // This would be implemented in the processAudioData method
        Log.d(TAG, "Input gain set to: $gain")
    }
    
    fun cleanup() {
        stopRouting()
    }
}

class VirtualAudioSource(private val context: Context) {
    
    companion object {
        private const val TAG = "VirtualAudioSource"
    }
    
    private var audioTrack: AudioTrack? = null
    private var fifoFile: File? = null
    private var fifoOutputStream: FileOutputStream? = null
    
    fun initialize(): Boolean {
        try {
            // Method 1: Try to create a virtual audio device using AudioTrack
            // This will play the audio through the system, making it available to other apps
            audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                44100,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT,
                AudioRecord.getMinBufferSize(44100, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT) * 4,
                AudioTrack.MODE_STREAM
            )
            
            if (audioTrack?.state == AudioTrack.STATE_INITIALIZED) {
                audioTrack?.play()
                Log.d(TAG, "AudioTrack virtual source initialized")
                return true
            }
            
            // Method 2: Try to create a FIFO pipe for advanced routing (requires root)
            // This is more complex and would need additional implementation
            
            return false
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing virtual audio source", e)
            return false
        }
    }
    
    fun writeAudioData(buffer: ByteArray, bytesRead: Int) {
        try {
            // Route audio data to the virtual source
            audioTrack?.write(buffer, 0, bytesRead)
            
            // If using FIFO, write to the pipe
            fifoOutputStream?.write(buffer, 0, bytesRead)
        } catch (e: Exception) {
            Log.e(TAG, "Error writing audio data", e)
        }
    }
    
    fun cleanup() {
        try {
            audioTrack?.stop()
            audioTrack?.release()
            audioTrack = null
            
            fifoOutputStream?.close()
            fifoOutputStream = null
            
            fifoFile?.delete()
            fifoFile = null
        } catch (e: Exception) {
            Log.e(TAG, "Error cleaning up virtual audio source", e)
        }
    }
}

sealed class AudioRoutingState {
    object Stopped : AudioRoutingState()
    object Starting : AudioRoutingState()
    object Routing : AudioRoutingState()
    object Stopping : AudioRoutingState()
    data class Error(val message: String) : AudioRoutingState()
}

enum class AudioInputSource {
    USB,
    MICROPHONE
}

