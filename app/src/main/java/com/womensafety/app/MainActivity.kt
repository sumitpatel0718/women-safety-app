package com.womensafety.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var voiceAssistant: VoiceAssistant
    private lateinit var emergencyManager: EmergencyManager
    private lateinit var locationHelper: LocationHelper

    private lateinit var fabMic: FloatingActionButton
    private lateinit var tvStatus: TextView
    private lateinit var btnSettings: Button
    private lateinit var btnAbout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fabMic = findViewById(R.id.fabMic)
        tvStatus = findViewById(R.id.tvStatus)
        btnSettings = findViewById(R.id.btnSettings)
        btnAbout = findViewById(R.id.btnAbout)

        emergencyManager = EmergencyManager(this)
        locationHelper = LocationHelper(this)

        voiceAssistant = VoiceAssistant(
            context = this,
            onDangerDetected = { handleDangerDetected() },
            onListeningStatus = { isListening, statusText ->
                runOnUiThread {
                    tvStatus.text = statusText
                    if (isListening) {
                        fabMic.animate().scaleX(1.2f).scaleY(1.2f).setDuration(300).start()
                    } else {
                        fabMic.animate().scaleX(1.0f).scaleY(1.0f).setDuration(300).start()
                    }
                }
            }
        )

        fabMic.setOnClickListener {
            voiceAssistant.startListening()
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val langCode = SharedPrefsHelper.getLanguage(this)
        voiceAssistant.init(langCode)
        
        val phone = SharedPrefsHelper.getEmergencyPhone(this)
        if (phone.isEmpty()) {
            tvStatus.text = "Please setup emergency contact!"
            tvStatus.setTextColor(android.graphics.Color.RED)
        } else {
            tvStatus.text = "Tap mic to speak"
            tvStatus.setTextColor(android.graphics.Color.parseColor("#333333"))
        }
    }

    private fun handleDangerDetected() {
        runOnUiThread {
            tvStatus.text = "EMERGENCY TRIGGERED!"
            tvStatus.setTextColor(android.graphics.Color.RED)
        }

        locationHelper.getCurrentLocation { location ->
            val phoneNumber = SharedPrefsHelper.getEmergencyPhone(this)
            emergencyManager.triggerEmergency(location, phoneNumber)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceAssistant.destroy()
    }
}
