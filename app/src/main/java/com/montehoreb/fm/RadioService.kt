package com.montehoreb.fm

import android.app.*
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.*
import androidx.core.app.NotificationCompat

class RadioService : Service() {
    private var player: MediaPlayer? = null
    companion object {
        const val STREAM = "https://streamsoymedios.com/8042/stream"
        var sonando = false
    }
    override fun onBind(intent: Intent?) = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "PLAY" -> play()
            "STOP" -> { stopRadio(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
        }
        return START_STICKY
    }
    private fun play() {
        if (sonando) return
        crearCanal()
        startForeground(1, notificacion())
        player = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
            setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            setDataSource(STREAM)
            setOnPreparedListener { it.start(); sonando = true }
            setOnErrorListener { _, _, _ ->
                sonando = false
                Handler(Looper.getMainLooper()).postDelayed({ if (!sonando) play() }, 3000)
                true
            }
            prepareAsync()
        }
    }
    private fun stopRadio() {
        sonando = false
        player?.stop(); player?.release(); player = null
    }
    private fun crearCanal() {
        if (Build.VERSION.SDK_INT >= 26) {
            val canal = NotificationChannel("radio", "Monte Horeb FM", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
        }
    }
    private fun notificacion(): Notification {
        val stopIntent = Intent(this, RadioService::class.java).setAction("STOP")
        val stopPending = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE)
        val abrir = PendingIntent.getActivity(this, 1, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, "radio")
            .setContentTitle("Monte Horeb FM")
            .setContentText("La Bendición en el Aire · En vivo")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(abrir)
            .addAction(android.R.drawable.ic_media_pause, "Detener", stopPending)
            .setOngoing(true)
            .build()
    }
    override fun onDestroy() { stopRadio(); super.onDestroy() }
}
