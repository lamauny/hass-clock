package io.github.leerumax.hassclock.alarm

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import io.github.leerumax.hassclock.compat.AudioOutputCompat
import io.github.leerumax.hassclock.data.ClockStore

/**
 * Where the phone's own alarm sounds go (alarms, timers, alarm preview, last-resort beeps).
 *
 * Android plays the alarm usage on the phone speaker, and also on a connected Bluetooth
 * speaker/headset (alarms must stay audible). With the "Bluetooth speaker if connected" setting,
 * it is one or the other: when a Bluetooth output is connected, sounds use the media usage / media
 * stream, which Android sends only to that output; otherwise the alarm usage on the phone speaker.
 */
object AlarmAudioOutput {

    /** Connected Bluetooth output to use, or null (setting off or nothing connected) = phone speaker. */
    fun bluetooth(context: Context): AudioOutputCompat.Output? {
        if (!ClockStore.get(context).current.settings.phoneAlarmUseBluetooth) return null
        return AudioOutputCompat.connectedBluetoothOutput(context)
    }

    fun attributes(bt: AudioOutputCompat.Output?, contentType: Int): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(if (bt != null) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_ALARM)
            .setContentType(contentType)
            .build()

    /** Stream for volume control and ToneGenerator. */
    fun stream(bt: AudioOutputCompat.Output?): Int =
        if (bt != null) AudioManager.STREAM_MUSIC else AudioManager.STREAM_ALARM

    /** Attributes + explicit routing (Android 9+) of a phone MediaPlayer. */
    fun setUp(mp: MediaPlayer, bt: AudioOutputCompat.Output?, contentType: Int) {
        mp.setAudioAttributes(attributes(bt, contentType))
        AudioOutputCompat.routeTo(mp, bt)
    }
}
