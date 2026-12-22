package com.ecoluxlink.tv

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.net.NetworkInterface

/**
 * Lightweight receiver landing screen.
 *
 * The receiver currently exposes its LAN address and a clear connection state.
 * WebRTC negotiation/video rendering is the next implementation milestone;
 * this screen deliberately does not claim a phone is connected until media
 * transport is implemented.
 */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var address: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(40, 32, 40, 32)
            setBackgroundColor(0xFF090D16.toInt())
        }
        val brand = TextView(this).apply {
            text = "EcoluxLink"
            textSize = 38f
            setTextColor(0xFFF4F7FF.toInt())
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "TV RECEIVER"
            textSize = 13f
            letterSpacing = 0.28f
            setTextColor(0xFF8FA7D9.toInt())
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Waiting for iPhone"
            textSize = 21f
            setTextColor(0xFFF4F7FF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 36, 0, 12)
        }
        address = TextView(this).apply {
            text = "Connect both devices to the same Wi-Fi"
            textSize = 15f
            setTextColor(0xFFB7C2D8.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        root.addView(brand)
        root.addView(subtitle)
        root.addView(status)
        root.addView(address)
        setContentView(root)
        address.text = "TV network: ${localIpv4Address() ?: "not available"}"
    }

    private fun localIpv4Address(): String? {
        return try {
            NetworkInterface.getNetworkInterfaces().toList()
                .flatMap { it.inetAddresses.toList() }
                .firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains(':') == false }
                ?.hostAddress
        } catch (_: Exception) {
            null
        }
    }
}
