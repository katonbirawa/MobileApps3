package com.example.mobileadvapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "course_table")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val courseCode: String,
    val courseName: String,
    val credits: Int,
    val lecturerName: String
)

