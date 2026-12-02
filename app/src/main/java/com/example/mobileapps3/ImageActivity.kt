package com.example.mobileapps3

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapps3.databinding.ActivityImageBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ImageActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageBinding
    private lateinit var settingPreferences: SettingPreferences

    // Langkah 2 & Tugas 1: Launcher SAF untuk mengambil foto & menyimpan URI ke DataStore
    private val getImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            try {
                // Mempertahankan izin akses URI gambar secara permanen
                contentResolver.takePersistableUriPermission(
                    selectedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: SecurityException) {
                e.printStackTrace()
            }

            // Tampilkan langsung ke ImageView
            binding.imageView.setImageURI(selectedUri)

            // Simpan URI ke DataStore Preferences
            lifecycleScope.launch {
                settingPreferences.saveProfileImageUri(selectedUri.toString())
                Toast.makeText(
                    this@ImageActivity,
                    "Foto profil berhasil disimpan!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        settingPreferences = SettingPreferences.getInstance(applicationContext.dataStore)

        // Tugas 2: Autoload foto profil yang tersimpan di DataStore saat aplikasi dibuka
        loadSavedProfileImage()

        // Tombol Pilih Foto Profil
        binding.btnSelectImage.setOnClickListener {
            getImageLauncher.launch("image/*")
        }

        // Tombol Lanjut ke Tampilan Lama (CourseActivity)
        binding.btnToCourse.setOnClickListener {
            val intent = Intent(this, CourseActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loadSavedProfileImage() {
        lifecycleScope.launch {
            val savedUriString = settingPreferences.getProfileImageUri().first()
            if (!savedUriString.isNullOrEmpty()) {
                try {
                    val savedUri = Uri.parse(savedUriString)
                    binding.imageView.setImageURI(savedUri)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}

