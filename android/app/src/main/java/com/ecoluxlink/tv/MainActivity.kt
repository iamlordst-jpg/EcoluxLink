package com.ecoluxlink.tv

import android.app.Activity
import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.net.NetworkInterface
import java.net.ServerSocket
import kotlin.concurrent.thread

/**
 * Lightweight LAN discovery endpoint and receiver landing screen.
 * Video negotiation/rendering is not implemented in this baseline yet.
 */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var address: TextView
    private var server: ServerSocket? = null
    private var nsdManager: NsdManager? = null
    private var registrationListener: NsdManager.RegistrationListener? = null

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
            text = "Starting local discovery…"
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
        startDiscoveryService()
    }

    private fun startDiscoveryService() {
        thread(name = "EcoluxLink-listener") {
            try {
                val socket = ServerSocket(0)
                server = socket
                runOnUiThread { registerBonjour(socket.localPort) }
                while (!socket.isClosed) {
                    val client = socket.accept()
                    client.getOutputStream().use { output ->
                        output.write("ECOLUXLINK/1\n".toByteArray())
                        output.flush()
                    }
                    client.close()
                }
            } catch (_: Exception) {
                runOnUiThread { status.text = "Receiver service unavailable" }
            }
        }
    }

    private fun registerBonjour(port: Int) {
        val manager = getSystemService(Context.NSD_SERVICE) as NsdManager
        nsdManager = manager
        val service = NsdServiceInfo().apply {
            serviceName = "EcoluxLink TV"
            serviceType = "_ecoluxlink._tcp."
            setPort(port)
        }
        val listener = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) {
                runOnUiThread { status.text = "Visible to nearby devices" }
            }
            override fun onRegistrationFailed(info: NsdServiceInfo, errorCode: Int) {
                runOnUiThread { status.text = "Network discovery unavailable ($errorCode)" }
            }
            override fun onServiceUnregistered(info: NsdServiceInfo) {}
            override fun onUnregistrationFailed(info: NsdServiceInfo, errorCode: Int) {}
        }
        registrationListener = listener
        manager.registerService(service, NsdManager.PROTOCOL_DNS_SD, listener)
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

    override fun onDestroy() {
        registrationListener?.let { listener ->
            try { nsdManager?.unregisterService(listener) } catch (_: Exception) {}
        }
        try { server?.close() } catch (_: Exception) {}
        super.onDestroy()
    }
}
