package com.outhebuilder.dailyrosary

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import androidx.annotation.RequiresApi
import java.util.Locale

class RosaryPlaybackService : Service(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var requestedVoiceName: String? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        tts = TextToSpeech(this, this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        requestedVoiceName = intent?.getStringExtra(EXTRA_VOICE_NAME)
        startForeground(NOTIFICATION_ID, buildNotification())
        if (::tts.isInitialized && tts.isSpeaking) tts.stop()
        return START_NOT_STICKY
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            stopSelf()
            return
        }
        tts.language = Locale.US
        val voices: Set<Voice> = tts.voices ?: emptySet()
        voices.firstOrNull { it.name == requestedVoiceName }?.let { tts.voice = it }
        tts.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) { stopSelf() }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { stopSelf() }
        })
        tts.speak(RosaryText.dailyRosary, TextToSpeech.QUEUE_FLUSH, null, "daily-rosary")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Daily Rosary")
            .setContentText("Playing the Rosary")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(openApp)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Rosary playback", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_PLAY = "com.outhebuilder.dailyrosary.PLAY"
        const val EXTRA_VOICE_NAME = "voice_name"
        private const val CHANNEL_ID = "rosary_playback"
        private const val NOTIFICATION_ID = 1001
    }
}
