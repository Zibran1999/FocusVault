package com.zibran.focusvault.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.zibran.focusvault.data.dpcblocker.dpc.DevicePolicyHelper
import com.zibran.focusvault.data.repository.room.RoomAppsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UnblockWorker(
    private val ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    companion object {
        const val KEY_PKG = "pkg"
        private const val TAG = "UnblockWorker"
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val pkg = inputData.getString(KEY_PKG)
        if (pkg.isNullOrBlank()) {
            return@withContext Result.failure()
        }

        try {
            // Unsuspend via DevicePolicyManager if DO
            try {
                if (DevicePolicyHelper.isDeviceOwner(ctx)) {
                    DevicePolicyHelper.setPackagesSuspended(ctx, arrayOf(pkg), false)
                } else {
                    // Not DO — nothing to do at OS level, we still remove DB rule
                    // Optionally log or notify user.
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to unsuspend package $pkg via DPM: ${e.localizedMessage}")
                // don't fail permanently — attempt DB clear below
            }

            // Clear DB entry
            val repo = RoomAppsRepository(ctx) // or obtain via DI
            repo.clearBlock(pkg)

            return@withContext Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "UnblockWorker error: ${e.message}", e)
            // retry on transient errors
            return@withContext Result.retry()
        }
    }
}
