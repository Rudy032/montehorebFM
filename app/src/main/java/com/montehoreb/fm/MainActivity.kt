package com.montehoreb.fm

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var btnPlay: Button
    private lateinit var estado: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(48, 80, 48, 48)
            setBackgroundColor(Color.parseColor("#031B4D"))
        }
        layout.addView(TextView(this).apply {
            text = "MONTE HOREB FM"; textSize = 32f
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
        layout.addView(TextView(this).apply {
            text = "LA BENDICIÓN EN EL AIRE"; textSize = 14f
            setTextColor(Color.parseColor("#FFD400")); gravity = Gravity.CENTER
            setPadding(0, 8, 0, 60)
        })
        btnPlay = Button(this).apply { text = "▶  ESCUCHAR EN VIVO"; textSize = 20f }
        estado = TextView(this).apply {
            text = "Radio pausada"; setTextColor(Color.WHITE)
            gravity = Gravity.CENTER; setPadding(0, 30, 0, 50)
        }
        btnPlay.setOnClickListener {
            val intent = Intent(this, RadioService::class.java)
            if (RadioService.sonando) {
                intent.action = "STOP"; startService(intent)
                btnPlay.text = "▶  ESCUCHAR EN VIVO"; estado.text = "Radio pausada"
            } else {
                intent.action = "PLAY"
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
                btnPlay.text = "❚❚  DETENER"; estado.text = "Sonando en vivo"
            }
        }
        layout.addView(btnPlay)
        layout.addView(estado)
        layout.addView(Button(this).apply {
            text = "Telegram"
            setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Radio_Monte_Horeb_Fm"))) }
        })
        layout.addView(Button(this).apply {
            text = "YouTube"
            setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@montehorebonline3977"))) }
        })
        layout.addView(TextView(this).apply {
            text = "© Monte Horeb FM - Todos los derechos reservados."
            setTextColor(Color.parseColor("#C9E6FF")); gravity = Gravity.CENTER
            setPadding(0, 60, 0, 0)
        })
        setContentView(layout)
    }
}
