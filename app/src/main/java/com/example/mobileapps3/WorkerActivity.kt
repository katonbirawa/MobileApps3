package com.example.mobileapps3

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.mobileapps3.databinding.ActivityWorkerBinding
import java.util.concurrent.TimeUnit

class WorkerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkerBinding
    private lateinit var workManager: WorkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWorkerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        workManager = WorkManager.getInstance(applicationContext)

        binding.btnStartWorker.setOnClickListener {
            startSyncWorker()
        }

        binding.btnStartPeriodic.setOnClickListener {
            startPeriodicCleanupWorker()
        }
    }

    private fun startSyncWorker() {
        // Tugas 3: Kriteria batasan eksekusi khusus (wajib Wi-Fi & baterai tidak lemah)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.UNMETERED)
            .setRequiresBatteryNotLow(true)
            .build()

        // Tugas 2: Kirim parameter nama akun pengunggah
        val inputData = workDataOf(
            SyncDataWorker.KEY_USER_NAME to "Deni (Mahasiswa AMIKOM)"
        )

        // Membangun permintaan eksekusi sekali jalan (OneTimeWorkRequest)
        val syncWorkRequest = OneTimeWorkRequestBuilder<SyncDataWorker>()
            .setConstraints(constraints)
            .setInputData(inputData)
            .build()

        workManager.enqueue(syncWorkRequest)

        // Memantau status eksekusi WorkInfo secara reaktif
        workManager.getWorkInfoByIdLiveData(syncWorkRequest.id).observe(this) { workInfo ->
            if (workInfo != null) {
                binding.tvWorkerStatus.text = "Status Task: ${workInfo.state.name}"

                if (workInfo.state == WorkInfo.State.SUCCEEDED) {
                    val outputMessage = workInfo.outputData.getString(SyncDataWorker.KEY_OUTPUT_MESSAGE)
                        ?: "Sinkronisasi selesai!"
                    binding.tvOutputResult.text = "Hasil Output: $outputMessage"
                    Toast.makeText(this, "Sinkronisasi Berhasil!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Tugas 1: Pengaturan Task Periodic WorkRequest (interval minimal 15 menit)
    private fun startPeriodicCleanupWorker() {
        val cleanupConstraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<PeriodicCleanupWorker>(
            2, TimeUnit.MINUTES
        )
            .setConstraints(cleanupConstraints)
            .build()

        // Mendaftarkan dengan enqueueUniquePeriodicWork agar tidak duplikat
        workManager.enqueueUniquePeriodicWork(
            "UniquePeriodicCleanupWork",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )

        binding.tvPeriodicStatus.text = "Status Periodic Cleanup: Dijadwalkan (tiap 2 menit)"
        Toast.makeText(this, "Periodic Cleanup Worker dijadwalkan!", Toast.LENGTH_SHORT).show()

        // Memantau status tugas periodic
        workManager.getWorkInfosForUniqueWorkLiveData("UniquePeriodicCleanupWork")
            .observe(this) { workInfos ->
                if (!workInfos.isNullOrEmpty()) {
                    val state = workInfos[0].state.name
                    binding.tvPeriodicStatus.text = "Status Periodic Cleanup: $state"
                }
            }
    }
}

