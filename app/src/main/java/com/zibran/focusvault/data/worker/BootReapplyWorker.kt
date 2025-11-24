package com.zibran.focusvault.data.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.zibran.focusvault.data.dpcblocker.dpc.DevicePolicyHelper
import com.zibran.focusvault.data.repository.room.RoomAppsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BootReapplyWorker(
    ctx: Context,
    params: WorkerParameters
) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val repo = RoomAppsRepository(applicationContext)
            val blockedList = repo.getAllBlockedOnce()
            val now = System.currentTimeMillis()
            blockedList.forEach { block ->
                if (block.blockedUntil > now) {
                    try {
                        if (DevicePolicyHelper.isDeviceOwner(applicationContext)) {
                            DevicePolicyHelper.setPackagesSuspended(applicationContext, arrayOf(block.packageName), true)
                        }
                    } catch (e: Exception) {
                        Log.e("BootReapplyWorker", "Failed to suspend ${block.packageName}: ${e.localizedMessage}")
                    }
                    WorkHelper.scheduleUnblock(applicationContext, block.packageName, block.blockedUntil)
                } else {
                    repo.clearBlock(block.packageName)
                }
            }
            return@withContext Result.success()
        } catch (e: Exception) {
            Log.e("BootReapplyWorker", "Error: ${e.message}", e)
            return@withContext Result.retry()
        }
    }
}
