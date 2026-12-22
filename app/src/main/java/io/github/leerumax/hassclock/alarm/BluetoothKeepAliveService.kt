package io.github.leerumax.hassclock.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import io.github.leerumax.hassclock.MainActivity
import io.github.leerumax.hassclock.R
import io.github.leerumax.hassclock.compat.AudioOutputCompat
import io.github.leerumax.hassclock.data.ClockStore
import io.github.leerumax.hassclock.util.LocaleHelper

/**
 * "Keep the Bluetooth speaker awake" (Settings > Clock & alarm).
 *
 * Many Bluetooth speakers turn themselves off after a few minutes without sound, so the speaker is
 * gone when the alarm rings. While a Bluetooth output is connected, this service plays the smallest
 * possible signal on it (+/-1 step of 16-bit audio, about -90 dBFS, 20 Hz: not strict digital
 * silence, which some speakers ignore), so the audio link stays open and the speaker sees a signal.
 * (A louder -60 dBFS signal was audible as background noise on some speakers.)
 *
 * - Media usage without audio focus: Android sends it only to the Bluetooth output, it mixes with
 *   alarms and with any music, and does not pause other apps.
 * - Nothing is played while no Bluetooth output is connected (checked every [CHECK_INTERVAL_MS]).
 * - Foreground service (required to run all night), with a low-priority ongoing notification.
 * - Costs some battery all night (Bluetooth audio link kept open): meant for a plugged-in phone.
 */
class BluetoothKeepAliveService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var track: AudioTrack? = null

    private val check = object : Runnable {
        override fun run() {
            if (!isEnabled(this@BluetoothKeepAliveService)) {
                stopSelfCleanly()
                return
            }
            val bt = AudioOutputCompat.connectedBluetoothOutput(this@BluetoothKeepAliveService)
            if (bt != null) startSignal() else stopSignal()
            handler.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val started = runCatching { startForeground(NOTIF_ID, buildNotification()) }
        if (started.isFailure) {
            Log.w(TAG, "Cannot run in the foreground now: ${started.exceptionOrNull()}")
            stopSelf()
            return START_NOT_STICKY
        }
        handler.removeCallbacks(check)
        handler.post(check)
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(check)
        stopSignal()
        super.onDestroy()
    }

    private fun startSignal() {
        if (track != null) return
        track = runCatching { buildTrack() }
            .onFailure { Log.w(TAG, "Keep-alive signal not started: $it") }
            .getOrNull()
        if (track != null) Log.i(TAG, "Bluetooth output connected: keep-alive signal on")
    }

    private fun stopSignal() {
        val t = track ?: return
        track = null
        runCatching { t.stop() }
        runCatching { t.release() }
        Log.i(TAG, "Keep-alive signal off")
    }

    /**
     * One second of a 20 Hz square wave at the lowest non-zero level (+/-1 of 32767, about -90 dBFS),
     * looped forever (static buffer: no CPU work while playing).
     */
    private fun buildTrack(): AudioTrack {
        val rate = SAMPLE_RATE
        val halfPeriod = (rate / (2 * SIGNAL_HZ)).toInt()
        val samples = ShortArray(rate) { i -> if ((i / halfPeriod) % 2 == 0) 1 else -1 }
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val format = AudioFormat.Builder()
            .setSampleRate(rate)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val t = AudioTrack(attrs, format, samples.size * 2, AudioTrack.MODE_STATIC, AudioManager.AUDIO_SESSION_ID_GENERATE)
        try {
            t.write(samples, 0, samples.size)
            t.setLoopPoints(0, samples.size, -1)
            t.play()
        } catch (e: Exception) {
            t.release()
            throw e
        }
        return t
    }

    private fun stopSelfCleanly() {
        handler.removeCallbacks(check)
        stopSignal()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun buildNotification(): Notification {
        val lctx = LocaleHelper.localizedContext(this)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val open = PendingIntent.getActivity(
            this, 7101,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val b = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, lctx.getString(R.string.notif_channel_bt_keepalive), NotificationManager.IMPORTANCE_MIN).apply {
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
            )
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setPriority(Notification.PRIORITY_MIN)
        }
        return b.setSmallIcon(R.drawable.ic_notif_alarm)
            .setContentTitle(lctx.getString(R.string.settings_bt_keepalive))
            .setContentText(lctx.getString(R.string.notif_bt_keepalive_text))
            .setContentIntent(open)
            .setOngoing(true)
            .setShowWhen(false)
            .build()
    }

    companion object {
        private const val TAG = "HassClock"
        private const val NOTIF_ID = 4110
        private const val CHANNEL_ID = "hassclock_bt_keepalive"
        private const val CHECK_INTERVAL_MS = 30_000L
        private const val SAMPLE_RATE = 8_000
        private const val SIGNAL_HZ = 20.0

        private fun isEnabled(context: Context): Boolean =
            ClockStore.get(context).current.settings.keepBluetoothAwake

        /**
         * Starts or stops the service to match the setting. Call it when the setting changes, when
         * the app opens and at boot. Android 12+ may refuse a start from the background (e.g. at boot
         * on Android 15+): the service then starts the next time the app is opened.
         */
        fun sync(context: Context) {
            val app = context.applicationContext
            val intent = Intent(app, BluetoothKeepAliveService::class.java)
            if (isEnabled(app)) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) app.startForegroundService(intent) else app.startService(intent)
                }.onFailure { Log.w(TAG, "Keep-alive service not started: $it") }
            } else {
                runCatching { app.stopService(intent) }
            }
        }
    }
}
