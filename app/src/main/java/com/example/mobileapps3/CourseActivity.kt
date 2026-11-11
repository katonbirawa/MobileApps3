package com.example.mobileapps3

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileadvapp.Course
import com.example.mobileadvapp.CourseViewModel
import com.example.mobileapps3.databinding.ActivityCourseBinding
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
        setupInputForm()
        observeCourseList()
    }

    private fun setupRecyclerView() {
        courseAdapter = CourseAdapter { course ->
            Toast.makeText(
                this,
                "Detail MK: ${course.courseName} (${course.credits} SKS)",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvCourses.apply {
            layoutManager = LinearLayoutManager(this@CourseActivity)
            adapter = courseAdapter
        }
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