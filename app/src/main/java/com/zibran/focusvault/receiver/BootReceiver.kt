package com.zibran.focusvault.receiver

import android.content.BroadcastReceiver
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import com.zibran.focusvault.data.worker.BootReapplyWorker

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.d(TAG, "Received intent: ${intent?.action}")
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return

        // Enqueue a one-off worker to do DB + DPM reapply work reliably
        val req = OneTimeWorkRequestBuilder<BootReapplyWorker>()
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) // optional
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            "boot_reapply_work",
            ExistingWorkPolicy.REPLACE,
            req
        )
    }
}
