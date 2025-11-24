package com.zibran.focusvault.data.worker

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

object WorkHelper {
    private const val TAG_PREFIX = "unblock_"

    fun scheduleUnblock(context: Context, packageName: String, unblockAtMillis: Long) {
        val now = System.currentTimeMillis()
        val delay = unblockAtMillis - now
        if (delay <= 0L) {
            // already expired — enqueue immediate worker
            val data = workDataOf(UnblockWorker.KEY_PKG to packageName)
            val req = OneTimeWorkRequestBuilder<UnblockWorker>().setInputData(data).build()
            WorkManager.getInstance(context).enqueue(req)
            return
        }

        val data = workDataOf(UnblockWorker.KEY_PKG to packageName)
        val workName = TAG_PREFIX + packageName

        val req = OneTimeWorkRequestBuilder<UnblockWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag(workName)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, req)
    }

    fun cancelUnblock(context: Context, packageName: String) {
        val workName = TAG_PREFIX + packageName
        WorkManager.getInstance(context).cancelUniqueWork(workName)
    }
}
