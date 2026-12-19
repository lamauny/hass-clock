package io.github.leerumax.hassclock.compat

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build

/**
 * Bluetooth output lookup for "Bluetooth speaker if connected" (AlarmService).
 *
 * AudioDeviceInfo / AudioManager.getDevices() exist from API 23 and MediaPlayer.setPreferredDevice()
 * from API 28, so callers only see an opaque [Output] and no API 23+ type appears in their
 * signatures.
 *
 * Android 5.x: no device list, but AudioManager.isBluetoothA2dpOn() tells whether a Bluetooth
 * speaker/headset is connected for media audio. Playback with the media usage then goes to it through
 * Android's normal media routing (no explicit device choice is needed or possible there).
 */
object AudioOutputCompat {

    /** A connected output device; wraps an AudioDeviceInfo (API 23+). */
    class Output internal constructor(internal val device: Any, val name: String)

    fun connectedBluetoothOutput(context: Context): Output? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Api23.find(context) else legacyA2dp(context)

    /** Android 5.x: A2DP connected for media audio (name not available without the Bluetooth permission). */
    private fun legacyA2dp(context: Context): Output? {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        @Suppress("DEPRECATION")
        val on = runCatching { am.isBluetoothA2dpOn }.getOrDefault(false)
        return if (on) Output(Unit, "Bluetooth") else null
    }

    /** Routes [mp] to [output] when the platform allows it (API 28+); otherwise Android's routing applies. */
    fun routeTo(mp: MediaPlayer, output: Output?) {
        if (output != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) Api28.route(mp, output)
    }

    /** Only loaded on API 23+ (guarded by the caller). */
    private object Api23 {
        fun find(context: Context): Output? {
            val types = buildSet {
                add(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(AudioDeviceInfo.TYPE_BLE_SPEAKER)
                    add(AudioDeviceInfo.TYPE_BLE_HEADSET)
                }
            }
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val dev = runCatching { am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull { it.type in types } }
                .getOrNull() ?: return null
            val name = dev.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth"
            return Output(dev, name)
        }
    }

    /** Only loaded on API 28+ (guarded by the caller). */
    private object Api28 {
        fun route(mp: MediaPlayer, output: Output) {
            runCatching { mp.setPreferredDevice(output.device as AudioDeviceInfo) }
        }
    }
}
