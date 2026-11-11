package com.example.mobileadvapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobileapps3.AppDatabase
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
}

