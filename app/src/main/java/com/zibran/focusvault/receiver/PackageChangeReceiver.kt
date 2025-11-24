package com.zibran.focusvault.receiver

import android.content.BroadcastReceiver
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.util.Log
import com.zibran.focusvault.data.dpcblocker.dpc.DevicePolicyHelper
import com.zibran.focusvault.data.repository.room.RoomAppsRepository
import com.zibran.focusvault.data.worker.WorkHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PackageChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Package added/replaced: Received intent: ${intent.action}")
        val pkg = intent.data?.schemeSpecificPart ?: return

        when (intent.action) {

            Intent.ACTION_PACKAGE_ADDED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                Log.d(TAG, "Package added/replaced: $pkg")

                val repo = RoomAppsRepository(context)

                CoroutineScope(Dispatchers.IO).launch {
                    val blockedUntil = repo.getBlockedUntil(pkg)
                    val now = System.currentTimeMillis()

                    if (blockedUntil > now) {
                        // Re-block on reinstall or update
                        if (DevicePolicyHelper.isDeviceOwner(context)) {
                            DevicePolicyHelper.setPackagesSuspended(
                                context,
                                arrayOf(pkg),
                                true
                            )
                        }

                        // Reschedule unblock
                        WorkHelper.scheduleUnblock(context, pkg, blockedUntil)
                    }
                }
            }
        }
    }
}
