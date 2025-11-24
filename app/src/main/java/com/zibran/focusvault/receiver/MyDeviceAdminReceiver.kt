package com.zibran.focusvault.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import android.util.Log

/**
 * Minimal DeviceAdminReceiver implementation.
 * This receiver must be declared in AndroidManifest with android:permission="android.permission.BIND_DEVICE_ADMIN"
 * and with meta-data pointing to res/xml/device_admin_receiver.xml
 */
class MyDeviceAdminReceiver : DeviceAdminReceiver() {

    private val TAG = "MyDeviceAdminReceiver"

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Device admin enabled")
        // Optional: brief user feedback
        Toast.makeText(context, "FocusVault device admin enabled", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "Device admin disabled")
        Toast.makeText(context, "FocusVault device admin disabled", Toast.LENGTH_SHORT).show()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        // You can inspect intent.action if needed for DEVICE_ADMIN_ENABLED / DISABLED etc.
        Log.d(TAG, "onReceive: action=${intent.action}")
    }

    // Optional: override other callbacks you need (onPasswordSucceeded, onPasswordFailed, etc.)
}
