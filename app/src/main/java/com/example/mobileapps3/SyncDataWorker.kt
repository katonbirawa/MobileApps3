package com.example.mobileapps3

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class SyncDataWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    companion object {
        const val KEY_USER_NAME = "KEY_USER_NAME"
        const val KEY_OUTPUT_MESSAGE = "KEY_OUTPUT_MESSAGE"
    }

    override suspend fun doWork(): Result {
        // Tugas 2: Membaca input data nama akun pengunggah
        val userName = inputData.getString(KEY_USER_NAME) ?: "Pengguna"
        Log.d("SyncWorker", "Proses sinkronisasi data untuk $userName dimulai di latar belakang...")

        return try {
            // Simulasi proses sinkronisasi jaringan/database selama 3 detik
            delay(3000)
            val syncedFilesCount = 15

            Log.d("SyncWorker", "Sinkronisasi data berhasil diselesaikan.")

            // Tugas 2: Mengembalikan output hasil pemrosesan
            val outputData = workDataOf(
                KEY_OUTPUT_MESSAGE to "Berhasil menyinkronkan $syncedFilesCount berkas oleh $userName!"
            )
            Result.success(outputData)
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sinkronisasi gagal: ${e.message}")
            Result.retry()
        }
    }
}

