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
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var usbManager: UsbManager
    private lateinit var output: TextView
    private val permissionAction = "com.palera1n.mobile.USB_PERMISSION"

    // User-selected target profile. USB descriptors alone cannot prove the iPhone model or iOS version.
    private val targetProfile = """
        Target profile
        iPhone 6s · A9 · iOS 15.8.8
        Upstream palera1n device/OS family: supported
        Android-native jailbreak engine: not ported
    """.trimIndent()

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
                    "Android USB permission: granted for ${device.deviceName}"
                } else {
                    "Android USB permission: denied"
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
        root.addView(TextView(this).apply {
            text = "palera1n mobile"
            textSize = 26f
        })
        root.addView(TextView(this).apply {
            text = "USB diagnostics · target profile 0.2.0"
            textSize = 14f
        })
        root.addView(TextView(this).apply {
            text = targetProfile
            textSize = 15f
            setPadding(0, 20, 0, 20)
        })
        root.addView(Button(this).apply {
            text = "Scan USB devices"
            setOnClickListener { refreshDevices() }
        })
        output = TextView(this).apply {
            textSize = 14f
            setTextIsSelectable(true)
            text = "Connect the iPhone using a USB OTG adapter, then scan."
        }
        root.addView(ScrollView(this).apply { addView(output) },
            LinearLayout.LayoutParams(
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
        val report = if (devices.isEmpty()) {
            "No USB devices found. Check the OTG adapter and cable."
        } else {
            devices.joinToString("\n\n") { device ->
                val isApple = device.vendorId == 0x05AC
                buildString {
                    append(if (isApple) "Apple USB device detected" else "USB device detected")
                    append("\nDevice path: ${device.deviceName}")
                    append("\nVID: %04x  PID: %04x".format(device.vendorId, device.productId))
                    append("\nInterfaces: ${device.interfaceCount}")
                    append("\nAndroid USB permission: ${usbManager.hasPermission(device)}")
                    if (isApple) {
                        append("\nModel/iOS version: not readable from these USB descriptors")
                    }
                    append("\nJailbreak engine: unavailable in this Android build")
                }
            }
        }
        output.text = report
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
    }

    private fun append(message: String) {
        output.append("\n\n$message")
    }

    override fun onDestroy() {
        unregisterReceiver(permissionReceiver)
        super.onDestroy()
    }
}
