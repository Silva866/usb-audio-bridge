package expo.modules.usbaudiobridge

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

class UsbAudioBridgeModule : Module() {
  override fun definition() = ModuleDefinition {
    Name("UsbAudioBridge")

    AsyncFunction("listAudioDevicesAsync") {
      val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
      audioManager.getDevices(AudioManager.GET_DEVICES_ALL)
        .filter { it.isSource || it.isSink }
        .map { it.toPayload() }
    }

    AsyncFunction("getBridgeStatusAsync") {
      BridgeRuntime.status()
    }

    AsyncFunction("startBridgeAsync") { inputId: Int, outputId: Int, sampleRate: Int, inputGain: Int ->
      UsbAudioBridgeService.start(context, inputId, outputId, sampleRate, inputGain)
      mapOf("accepted" to true)
    }

    AsyncFunction("stopBridgeAsync") {
      UsbAudioBridgeService.stop(context)
      BridgeRuntime.stop()
      BridgeRuntime.status()
    }
  }

  private val context: Context
    get() = requireNotNull(appContext.reactContext)

  private fun AudioDeviceInfo.toPayload(): Map<String, Any> = mapOf(
    "id" to id,
    "name" to productName.toString().ifBlank { deviceTypeName(type) },
    "direction" to if (isSource && isSink) "duplex" else if (isSource) "input" else "output",
    "transport" to transportFor(type),
    "isUsbAudio" to isUsbAudio(),
    "sampleRates" to sampleRates.toList(),
    "channelCounts" to channelCounts.toList(),
    "encodings" to encodings.map { it.toString() },
  )

  private fun AudioDeviceInfo.isUsbAudio(): Boolean = type == AudioDeviceInfo.TYPE_USB_DEVICE ||
    type == AudioDeviceInfo.TYPE_USB_HEADSET || type == AudioDeviceInfo.TYPE_USB_ACCESSORY

  private fun transportFor(type: Int): String = when (type) {
    AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_USB_ACCESSORY -> "usb"
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "bluetooth"
    AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET -> "wired"
    AudioDeviceInfo.TYPE_BUILTIN_MIC, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "built-in"
    else -> "other"
  }

  private fun deviceTypeName(type: Int): String = when (type) {
    AudioDeviceInfo.TYPE_USB_DEVICE -> "Interface USB"
    AudioDeviceInfo.TYPE_USB_HEADSET -> "Headset USB"
    AudioDeviceInfo.TYPE_USB_ACCESSORY -> "Acessório USB"
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Áudio Bluetooth"
    AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Fones com fio"
    AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Headset com fio"
    AudioDeviceInfo.TYPE_BUILTIN_MIC -> "Microfone do aparelho"
    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Alto-falante do aparelho"
    else -> "Dispositivo de áudio"
  }
}
