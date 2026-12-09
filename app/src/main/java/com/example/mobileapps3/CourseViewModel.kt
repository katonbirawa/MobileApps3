package com.example.mobileapps3

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileadvapp.Course
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class CourseViewModel(application: Application) : AndroidViewModel(application) {
    private val courseDao = AppDatabase.getDatabase(application).courseDao()

    val allCourses: Flow<List<Course>> = courseDao.getAllCourses()

    fun insertCourse(course: Course) {
        viewModelScope.launch {
            courseDao.insertCourse(course)
        }
    }

    fun updateCourse(course: Course) {
        viewModelScope.launch {
            courseDao.updateCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            courseDao.deleteCourse(course)
        }
    }
}