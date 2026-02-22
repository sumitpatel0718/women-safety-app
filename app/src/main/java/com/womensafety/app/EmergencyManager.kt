package com.womensafety.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.location.Location

class EmergencyManager(private val context: Context) {

    fun triggerEmergency(location: Location?, phoneNumber: String) {
        if (phoneNumber.isBlank()) {
            Toast.makeText(context, "Please set an emergency number in Settings!", Toast.LENGTH_LONG).show()
            return
        }

        // 1. Share Location via WhatsApp
        shareLocationViaWhatsApp(location, phoneNumber)

        // 2. Call Emergency Number directly
        callEmergencyNumber(phoneNumber)
    }

    private fun shareLocationViaWhatsApp(location: Location?, phoneNumber: String) {
        val message = if (location != null) {
            "🚨 EMERGENCY! I need help. My current location: https://maps.google.com/?q=${location.latitude},${location.longitude}"
        } else {
            "🚨 EMERGENCY! I need help, but my GPS location is currently unavailable."
        }

        try {
            // Using wa.me deep link to directly open chat with pre-filled message
            val cleanPhone = phoneNumber.replace("+", "").replace(" ", "")
            val url = "https://wa.me/$cleanPhone?text=${Uri.encode(message)}"
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to open WhatsApp.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun callEmergencyNumber(phoneNumber: String) {
        try {
            val intent = Intent(Intent.ACTION_CALL)
            intent.data = Uri.parse("tel:$phoneNumber")
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        } catch (e: SecurityException) {
            Toast.makeText(context, "Call permission not granted", Toast.LENGTH_SHORT).show()
        }
    }
}
