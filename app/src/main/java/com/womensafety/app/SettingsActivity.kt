package com.womensafety.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var etPhone: EditText
    private lateinit var spinnerLang: Spinner
    private lateinit var btnSave: Button

    private val languages = arrayOf(
        Pair("English (US)", "en-US"),
        Pair("English (India)", "en-IN"),
        Pair("Hindi (India)", "hi-IN"),
        Pair("Spanish", "es-ES"),
        Pair("French", "fr-FR")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        etPhone = findViewById(R.id.etPhone)
        spinnerLang = findViewById(R.id.spinnerLang)
        btnSave = findViewById(R.id.btnSave)

        // Load current
        etPhone.setText(SharedPrefsHelper.getEmergencyPhone(this))
        val currentLangCode = SharedPrefsHelper.getLanguage(this)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languages.map { it.first })
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLang.adapter = adapter

        val selectedIndex = languages.indexOfFirst { it.second == currentLangCode }
        if (selectedIndex >= 0) {
            spinnerLang.setSelection(selectedIndex)
        }

        btnSave.setOnClickListener {
            val phone = etPhone.text.toString().trim()
            if (phone.isEmpty()) {
                Toast.makeText(this, "Please enter a valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedLang = languages[spinnerLang.selectedItemPosition].second

            SharedPrefsHelper.saveEmergencyPhone(this, phone)
            SharedPrefsHelper.saveLanguage(this, selectedLang)

            Toast.makeText(this, "Settings Saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        }

        checkPermissions()
    }

    private fun checkPermissions() {
        val permissions = arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.CALL_PHONE
        )

        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, notGranted.toTypedArray(), 100)
        }
    }
}
