package com.example.mobileapps3

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.mobileapps3.databinding.ActivityAsyncBinding
import kotlinx.coroutines.launch

class AsyncActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAsyncBinding
    private val asyncViewModel: AsyncViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAsyncBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStartProcess.setOnClickListener {
            asyncViewModel.startDataFetch(simulateError = false)
        }

        binding.btnStartError.setOnClickListener {
            asyncViewModel.startDataFetch(simulateError = true)
        }

        binding.btnCancelProcess.setOnClickListener {
            asyncViewModel.cancelFetch()
        }

        observeStates()
    }

    private fun observeStates() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    asyncViewModel.progressState.collect { progress ->
                        binding.progressBar.progress = progress
                    }
                }
                launch {
                    asyncViewModel.profileState.collect { profile ->
                        binding.tvProfile.text = profile
                    }
                }
                launch {
                    asyncViewModel.statusMessage.collect { message ->
                        binding.tvStatus.text = message
                    }
                }
            }
        }
    }
}
