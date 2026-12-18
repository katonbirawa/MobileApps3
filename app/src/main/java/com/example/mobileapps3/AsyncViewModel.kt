package com.example.mobileapps3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class AsyncViewModel : ViewModel() {

    private val _progressState = MutableStateFlow(0)
    val progressState: StateFlow<Int> = _progressState

    private val _profileState = MutableStateFlow("Memuat profil...")
    val profileState: StateFlow<String> = _profileState

    private val _statusMessage = MutableStateFlow("Siap mengunduh")
    val statusMessage: StateFlow<String> = _statusMessage

    // Tugas 3: Menyimpan referensi Job untuk pembatalan
    private var fetchJob: Job? = null

    fun startDataFetch(simulateError: Boolean = false) {
        // Batalkan proses sebelumnya jika masih berjalan
        fetchJob?.cancel()

        _progressState.value = 0
        _profileState.value = "Memuat profil..."
        _statusMessage.value = "Progres Unduhan: 0%"

        fetchJob = viewModelScope.launch {
            // Tugas 1: Menggabungkan 2 Flow (progres & profil) dengan operator combine
            combine(
                NetworkSimulator.fetchRealtimeData(simulateError),
                NetworkSimulator.fetchUserProfile()
            ) { progress, userName ->
                Pair(progress, userName)
            }
                // Tugas 2: Penanganan error dengan operator catch
                .catch { e ->
                    _statusMessage.value = "Error: ${e.message}"
                }
                .collect { (progress, userName) ->
                    _progressState.value = progress
                    _profileState.value = "Profil Pengguna: $userName"
                    _statusMessage.value = "Progres Unduhan: $progress%"
                }
        }
    }

    // Tugas 3: Pembatalan Coroutine secara aman
    fun cancelFetch() {
        fetchJob?.cancel()
        fetchJob = null
        _statusMessage.value = "Progres Dihentikan / Dibatalkan oleh Pengguna"
    }
}