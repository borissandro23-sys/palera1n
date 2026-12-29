package com.palera1n.mobile

import android.app.Activity
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var usbManager: UsbManager
    private lateinit var output: TextView

    private val permissionAction = "com.palera1n.mobile.USB_PERMISSION"

    private val permissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != permissionAction) return
            val device = if (Build.VERSION.SDK_INT >= 33) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }
            val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
            append(
                if (granted && device != null) {
                    "USB permission granted for ${device.deviceName}"
                } else {
                    "USB permission was not granted."
                }
            )
            refreshDevices()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
        }
        val title = TextView(this).apply {
            text = "palera1n mobile"
            textSize = 26f
        }
        val subtitle = TextView(this).apply {
            text = "Android USB diagnostics · 0.1.0"
            textSize = 14f
        }
        output = TextView(this).apply {
            textSize = 14f
            setTextIsSelectable(true)
            text = "Connect an iPhone using USB OTG, then scan."
        }
        val scan = Button(this).apply {
            text = "Scan USB devices"
            setOnClickListener { refreshDevices() }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(scan)
        val scroll = ScrollView(this).apply { addView(output) }
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)

        val filter = IntentFilter(permissionAction)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(permissionReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(permissionReceiver, filter)
        }
        refreshDevices()
    }

    private fun refreshDevices() {
        val devices = usbManager.deviceList.values
        output.text = if (devices.isEmpty()) {
            "No USB devices found. Check the OTG adapter and cable."
        } else {
            devices.joinToString("\n\n") { device ->
                "Device: ${device.deviceName}\n" +
                    "VID: %04x  PID: %04x\n".format(device.vendorId, device.productId) +
                    "Interfaces: ${device.interfaceCount}\n" +
                    "Permission: ${usbManager.hasPermission(device)}"
            }
        }
        devices.forEach { device ->
            if (!usbManager.hasPermission(device)) requestUsbPermission(device)
        }
    }

    private fun requestUsbPermission(device: UsbDevice) {
        val intent = Intent(permissionAction).setPackage(packageName)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0
        val pendingIntent = PendingIntent.getBroadcast(this, device.deviceId, intent, flags)
        usbManager.requestPermission(device, pendingIntent)
        append("\nRequested Android USB permission for VID %04x / PID %04x."
            .format(device.vendorId, device.productId))
    }

    private fun append(message: String) {
        output.append("\n\n$message")
    }

    override fun onDestroy() {
        unregisterReceiver(permissionReceiver)
        super.onDestroy()
    }
}
