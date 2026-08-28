package expo.modules.usbaudiobridge

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.IBinder

class UsbAudioBridgeService : Service() {
  companion object {
    const val ACTION_START = "expo.modules.usbaudiobridge.START"
    const val ACTION_STOP = "expo.modules.usbaudiobridge.STOP"
    const val EXTRA_INPUT_ID = "inputId"
    const val EXTRA_OUTPUT_ID = "outputId"
    const val EXTRA_SAMPLE_RATE = "sampleRate"
    const val EXTRA_INPUT_GAIN = "inputGain"
    private const val CHANNEL_ID = "usb_audio_bridge"
    private const val NOTIFICATION_ID = 2402

    fun start(context: Context, inputId: Int, outputId: Int, sampleRate: Int, inputGain: Int) {
      val intent = Intent(context, UsbAudioBridgeService::class.java)
        .setAction(ACTION_START)
        .putExtra(EXTRA_INPUT_ID, inputId)
        .putExtra(EXTRA_OUTPUT_ID, outputId)
        .putExtra(EXTRA_SAMPLE_RATE, sampleRate)
        .putExtra(EXTRA_INPUT_GAIN, inputGain)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
    }

    fun stop(context: Context) {
      context.stopService(Intent(context, UsbAudioBridgeService::class.java))
    }
  }

  private lateinit var audioManager: AudioManager
  private val deviceCallback = object : AudioDeviceCallback() {
    override fun onAudioDevicesRemoved(removedDevices: Array<AudioDeviceInfo>) {
      val status = BridgeRuntime.status()
      val inputId = status["inputId"] as? Int
      val outputId = status["outputId"] as? Int
      if (removedDevices.any { it.id == inputId || it.id == outputId }) stopSelf()
    }
  }

  override fun onCreate() {
    super.onCreate()
    audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    audioManager.registerAudioDeviceCallback(deviceCallback, null)
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopSelf()
      return START_NOT_STICKY
    }

    startForegroundCompat(buildNotification("Preparando ponte USB estéreo"))
    val inputId = intent?.getIntExtra(EXTRA_INPUT_ID, -1) ?: -1
    val outputId = intent?.getIntExtra(EXTRA_OUTPUT_ID, -1) ?: -1
    val sampleRate = intent?.getIntExtra(EXTRA_SAMPLE_RATE, 48_000) ?: 48_000
    val inputGain = intent?.getIntExtra(EXTRA_INPUT_GAIN, 50) ?: 50
    val input = findDevice(inputId)
    val output = findDevice(outputId)

    if (input == null || output == null) {
      stopSelf()
      return START_NOT_STICKY
    }

    try {
      BridgeRuntime.start(input, output, sampleRate, inputGain)
      val configuredRate = BridgeRuntime.status()["sampleRate"] ?: sampleRate
      (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(
        NOTIFICATION_ID,
        buildNotification("USB estéreo ativo em ${configuredRate} Hz"),
      )
    } catch (_: Throwable) {
      stopSelf()
      return START_NOT_STICKY
    }
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    audioManager.unregisterAudioDeviceCallback(deviceCallback)
    BridgeRuntime.stop()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null

  private fun findDevice(id: Int): AudioDeviceInfo? =
    audioManager.getDevices(AudioManager.GET_DEVICES_ALL).firstOrNull { it.id == id }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "USB Audio Bridge",
        NotificationManager.IMPORTANCE_LOW,
      ).apply { description = "Status da ponte de áudio USB em segundo plano" }
      (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
    }
  }

  private fun buildNotification(text: String): Notification {
    val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(this, CHANNEL_ID) else Notification.Builder(this)
    return builder
      .setSmallIcon(android.R.drawable.stat_sys_headset)
      .setContentTitle("USB Audio Bridge")
      .setContentText(text)
      .setOngoing(true)
      .setCategory(Notification.CATEGORY_SERVICE)
      .build()
  }

  private fun startForegroundCompat(notification: Notification) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
    } else {
      startForeground(NOTIFICATION_ID, notification)
    }
  }
}
