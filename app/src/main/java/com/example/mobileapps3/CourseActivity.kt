package com.example.mobileapps3

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileadvapp.Course
import com.example.mobileapps3.databinding.ActivityCourseBinding
import com.example.mobileapps3.databinding.DialogEditCourseBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class CourseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCourseBinding
    private lateinit var courseAdapter: CourseAdapter
    private val courseViewModel: CourseViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSwipeToDelete()
        setupInputForm()
        observeCourseList()
    }

    private fun setupRecyclerView() {
        // Tugas 3: Saat item diklik, tampilkan dialog form edit terisi data lama
        courseAdapter = CourseAdapter { course ->
            showEditDialog(course)
        }

        binding.rvCourses.apply {
            layoutManager = LinearLayoutManager(this@CourseActivity)
            adapter = courseAdapter
        }
    }

    // Tugas 2: Gesture Swipe-to-Delete pada RecyclerView
    private fun setupSwipeToDelete() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val courseToDelete = courseAdapter.currentList[position]
                confirmDelete(courseToDelete, position)
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.rvCourses)
    }

    // Dialog Konfirmasi Penghapusan (MaterialAlertDialogBuilder)
    private fun confirmDelete(course: Course, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Mata Kuliah")
            .setMessage("Apakah Anda yakin ingin menghapus mata kuliah ${course.courseName}?")
            .setCancelable(false)
            .setPositiveButton("Hapus") { _, _ ->
                courseViewModel.deleteCourse(course)
                Toast.makeText(this, "Mata kuliah berhasil dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                // Kembalikan tampilan item yang tergeser ke posisi semula
                courseAdapter.notifyItemChanged(position)
                dialog.dismiss()
            }
            .show()
    }

    // Tugas 3: Dialog Form Edit Mata Kuliah (Pre-filled)
    private fun showEditDialog(course: Course) {
        val dialogBinding = DialogEditCourseBinding.inflate(layoutInflater)

        // Isi kolom input dengan data mata kuliah saat ini
        dialogBinding.etEditCourseCode.setText(course.courseCode)
        dialogBinding.etEditCourseName.setText(course.courseName)
        dialogBinding.etEditCredits.setText(course.credits.toString())
        dialogBinding.etEditLecturerName.setText(course.lecturerName)

        MaterialAlertDialogBuilder(this)
            .setTitle("Edit Data Mata Kuliah")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val newCode = dialogBinding.etEditCourseCode.text.toString().trim()
                val newName = dialogBinding.etEditCourseName.text.toString().trim()
                val newCreditsStr = dialogBinding.etEditCredits.text.toString().trim()
                val newLecturer = dialogBinding.etEditLecturerName.text.toString().trim()

                if (newCode.isNotEmpty() && newName.isNotEmpty() && newCreditsStr.isNotEmpty() && newLecturer.isNotEmpty()) {
                    // Pertahankan Primary Key (id = course.id) agar Room melakukan UPDATE, bukan INSERT baru
                    val updatedCourse = course.copy(
                        courseCode = newCode,
                        courseName = newName,
                        credits = newCreditsStr.toIntOrNull() ?: course.credits,
                        lecturerName = newLecturer
                    )
                    courseViewModel.updateCourse(updatedCourse)
                    Toast.makeText(this, "Perubahan berhasil disimpan", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupInputForm() {
        binding.btnSave.setOnClickListener {
            val code = binding.etCourseCode.text.toString().trim()
            val name = binding.etCourseName.text.toString().trim()
            val creditsStr = binding.etCredits.text.toString().trim()
            val lecturer = binding.etLecturerName.text.toString().trim()

            if (code.isNotEmpty() && name.isNotEmpty() && creditsStr.isNotEmpty() && lecturer.isNotEmpty()) {
                val newCourse = Course(
                    courseCode = code,
                    courseName = name,
                    credits = creditsStr.toIntOrNull() ?: 0,
                    lecturerName = lecturer
                )
                courseViewModel.insertCourse(newCourse)

                binding.etCourseCode.text?.clear()
                binding.etCourseName.text?.clear()
                binding.etCredits.text?.clear()
                binding.etLecturerName.text?.clear()
            } else {
                Toast.makeText(this, "Harap isi semua kolom!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeCourseList() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                courseViewModel.allCourses.collect { courseList ->
                    courseAdapter.submitList(courseList)
                }
            }
        }
    }
}