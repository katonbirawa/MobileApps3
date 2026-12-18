package com.example.mobileapps3

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object NetworkSimulator {

    // Langkah 1 & Tugas 2: Simulasi progres unduhan dengan opsi lempar error
    fun fetchRealtimeData(simulateError: Boolean = false): Flow<Int> = flow {
        for (i in 1..5) {
            delay(1000) // Simulasi latency jaringan 1 detik
            val progress = i * 20

            // Tugas 2: Lempar IllegalStateException pada progres 60% jika mode error aktif
            if (simulateError && progress == 60) {
                throw IllegalStateException("Koneksi jaringan terputus pada 60%!")
            }

            emit(progress)
        }
    }.flowOn(Dispatchers.IO)

    // Tugas 1: Simulasi pengambilan profil pengguna setelah delay 2 detik
    fun fetchUserProfile(): Flow<String> = flow {
        delay(2000)
        emit("Deni (Mahasiswa AMIKOM)")
    }.flowOn(Dispatchers.IO)
}