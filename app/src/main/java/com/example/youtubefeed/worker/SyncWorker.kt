package com.example.youtubefeed.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.youtubefeed.YouTubeFeedApp

class SyncWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        YouTubeFeedApp.instance.repository.refreshAll()
        Result.success()
    } catch (t: Throwable) {
        Result.retry()
    }
}
