package com.zibran.focusvault.data.dpcblocker.dpc

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.zibran.focusvault.receiver.MyDeviceAdminReceiver

object DevicePolicyHelper {
    private const val TAG = "DevicePolicyHelper"

    private fun dpm(context: Context): DevicePolicyManager? =
        context.getSystemService(DevicePolicyManager::class.java)

    private fun admin(context: Context): ComponentName =
        ComponentName(context, MyDeviceAdminReceiver::class.java)

    fun isDeviceOwner(context: Context): Boolean =
        dpm(context)?.isDeviceOwnerApp(context.packageName) ?: false

    /**
     * Suspend or unsuspend packages. Throws IllegalStateException if not DO.
     */
    @Throws(IllegalStateException::class)
    fun setPackagesSuspended(context: Context, packages: Array<String>, suspended: Boolean) {
        val d = dpm(context) ?: throw IllegalStateException("DevicePolicyManager not available")
        if (!d.isDeviceOwnerApp(context.packageName)) {
            throw IllegalStateException("App is not device owner")
        }
        try {
            d.setPackagesSuspended(admin(context), packages, suspended)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setPackagesSuspended: ${e.message}", e)
            throw e
        }
    }

    /**
     * Prevent uninstall of package (DO only). Use for your own DPC when appropriate.
     */
    @Throws(IllegalStateException::class)
    fun setUninstallBlocked(context: Context, packageName: String, blocked: Boolean) {
        val d = dpm(context) ?: throw IllegalStateException("DevicePolicyManager not available")
        if (!d.isDeviceOwnerApp(context.packageName)) {
            throw IllegalStateException("App is not device owner")
        }
        try {
            d.setUninstallBlocked(admin(context), packageName, blocked)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to setUninstallBlocked: ${e.message}", e)
            throw e
        }
    }
}
