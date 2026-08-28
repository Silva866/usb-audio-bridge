package expo.modules.usbaudiobridge

import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Process
import kotlin.math.max

/** Mantém o ciclo de captura/reprodução isolado da interface React Native. */
object BridgeRuntime {
  private const val DEFAULT_SAMPLE_RATE = 48_000
  private const val BUFFER_FACTOR = 4

  @Volatile private var running = false
  @Volatile private var currentInputId: Int? = null
  @Volatile private var currentOutputId: Int? = null
  @Volatile private var activeSampleRate: Int? = null
  @Volatile private var lastError: String? = null

  private var worker: Thread? = null
  private var recorder: AudioRecord? = null
  private var player: AudioTrack? = null

  @Synchronized
  fun start(input: AudioDeviceInfo, output: AudioDeviceInfo, requestedSampleRate: Int, inputGain: Int): Map<String, Any?> {
    stop()

    require(input.isSource) { "O dispositivo de entrada selecionado não pode capturar áudio." }
    require(output.isSink) { "O dispositivo de saída selecionado não pode reproduzir áudio." }
    require(input.isUsbAudio()) { "Selecione uma interface USB de áudio como entrada." }
    require(input.supportsStereo()) { "A entrada USB selecionada não informa suporte a áudio estéreo." }
    require(output.supportsStereo()) { "A saída selecionada não informa suporte a áudio estéreo." }

    val sampleRate = chooseSampleRate(input, output, requestedSampleRate)
      ?: throw IllegalStateException("Entrada e saída não possuem uma taxa de amostragem estéreo compatível.")

    val inputFormat = AudioFormat.Builder()
      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
      .setSampleRate(sampleRate)
      .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
      .build()
    val outputFormat = AudioFormat.Builder()
      .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
      .setSampleRate(sampleRate)
      .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
      .build()
    val inputMinimum = AudioRecord.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_IN_STEREO,
      AudioFormat.ENCODING_PCM_16BIT,
    )
    val outputMinimum = AudioTrack.getMinBufferSize(
      sampleRate,
      AudioFormat.CHANNEL_OUT_STEREO,
      AudioFormat.ENCODING_PCM_16BIT,
    )
    require(inputMinimum > 0 && outputMinimum > 0) { "O Android não conseguiu criar o formato PCM estéreo solicitado." }
    val bufferSize = max(inputMinimum, outputMinimum) * BUFFER_FACTOR

    val nextRecorder = AudioRecord.Builder()
      .setAudioSource(MediaRecorder.AudioSource.UNPROCESSED)
      .setAudioFormat(inputFormat)
      .setBufferSizeInBytes(bufferSize)
      .build()
    val nextPlayer = AudioTrack.Builder()
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build(),
      )
      .setAudioFormat(outputFormat)
      .setBufferSizeInBytes(bufferSize)
      .setTransferMode(AudioTrack.MODE_STREAM)
      .build()

    try {
      require(nextRecorder.setPreferredDevice(input)) { "O Android recusou a entrada USB selecionada." }
      require(nextPlayer.setPreferredDevice(output)) { "O Android recusou a saída física selecionada." }
      require(nextRecorder.state == AudioRecord.STATE_INITIALIZED) { "Não foi possível inicializar a captura USB." }
      require(nextPlayer.state == AudioTrack.STATE_INITIALIZED) { "Não foi possível inicializar a saída de áudio." }

      recorder = nextRecorder
      player = nextPlayer
      currentInputId = input.id
      currentOutputId = output.id
      activeSampleRate = sampleRate
      lastError = null
      running = true
      worker = Thread({ bridgeLoop(bufferSize, inputGain.coerceIn(0, 100) / 50f) }, "UsbAudioBridge").also { it.start() }
      return status()
    } catch (error: Throwable) {
      nextRecorder.release()
      nextPlayer.release()
      running = false
      currentInputId = null
      currentOutputId = null
      activeSampleRate = null
      lastError = error.message ?: "Não foi possível iniciar a ponte de áudio."
      throw error
    }
  }

  @Synchronized
  fun stop(): Map<String, Any?> {
    running = false
    worker?.interrupt()
    worker = null
    recorder?.runCatching { stop() }
    player?.runCatching { pause(); flush() }
    recorder?.release()
    player?.release()
    recorder = null
    player = null
    currentInputId = null
    currentOutputId = null
    activeSampleRate = null
    return status()
  }

  fun status(): Map<String, Any?> = mapOf(
    "isRunning" to running,
    "inputId" to currentInputId,
    "outputId" to currentOutputId,
    "sampleRate" to activeSampleRate,
    "errorMessage" to lastError,
  )

  private fun bridgeLoop(bufferSize: Int, gain: Float) {
    Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
    val localRecorder = recorder ?: return
    val localPlayer = player ?: return
    val buffer = ByteArray(bufferSize)

    try {
      localRecorder.startRecording()
      localPlayer.play()
      while (running && !Thread.currentThread().isInterrupted) {
        val bytesRead = localRecorder.read(buffer, 0, buffer.size, AudioRecord.READ_BLOCKING)
        if (bytesRead > 0) {
          applyPcm16Gain(buffer, bytesRead, gain)
          localPlayer.write(buffer, 0, bytesRead, AudioTrack.WRITE_BLOCKING)
        } else if (bytesRead < 0) {
          throw IllegalStateException("A captura de áudio foi interrompida pelo Android (código $bytesRead).")
        }
      }
    } catch (error: Throwable) {
      if (running) lastError = error.message ?: "A ponte de áudio foi interrompida."
    } finally {
      running = false
      localRecorder.runCatching { stop() }
      localPlayer.runCatching { pause(); flush() }
    }
  }

  /** 50% preserva a amplitude; 100% aplica até +6 dB com saturação segura. */
  private fun applyPcm16Gain(buffer: ByteArray, byteCount: Int, gain: Float) {
    if (gain == 1f) return
    var index = 0
    while (index + 1 < byteCount) {
      val sample = (((buffer[index + 1].toInt()) shl 8) or (buffer[index].toInt() and 0xff)).toShort().toInt()
      val adjusted = (sample * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
      buffer[index] = (adjusted and 0xff).toByte()
      buffer[index + 1] = ((adjusted shr 8) and 0xff).toByte()
      index += 2
    }
  }

  private fun chooseSampleRate(
    input: AudioDeviceInfo,
    output: AudioDeviceInfo,
    requestedSampleRate: Int,
  ): Int? {
    val preferred = listOf(requestedSampleRate, DEFAULT_SAMPLE_RATE, 44_100).distinct()
    return preferred.firstOrNull { sampleRate ->
      input.supportsSampleRate(sampleRate) && output.supportsSampleRate(sampleRate)
    }
  }

  private fun AudioDeviceInfo.isUsbAudio(): Boolean = type == AudioDeviceInfo.TYPE_USB_DEVICE ||
    type == AudioDeviceInfo.TYPE_USB_HEADSET || type == AudioDeviceInfo.TYPE_USB_ACCESSORY

  private fun AudioDeviceInfo.supportsStereo(): Boolean = channelCounts.isEmpty() || channelCounts.contains(2)

  private fun AudioDeviceInfo.supportsSampleRate(sampleRate: Int): Boolean =
    sampleRates.isEmpty() || sampleRates.contains(sampleRate)
}
