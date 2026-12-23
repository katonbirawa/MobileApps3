package com.example.mobileapps3

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay

class PeriodicCleanupWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        Log.d("PeriodicCleanup", "Memulai pembersihan berkas cache/temporary...")
        return try {
            // Simulasi pembersihan cache selama 2 detik
            delay(2000)
            Log.d("PeriodicCleanup", "Pembersihan cache selesai.")
            Result.success()
        } catch (e: Exception) {
            Log.e("PeriodicCleanup", "Pembersihan gagal: ${e.message}")
            Result.retry()
        }
    }
}

