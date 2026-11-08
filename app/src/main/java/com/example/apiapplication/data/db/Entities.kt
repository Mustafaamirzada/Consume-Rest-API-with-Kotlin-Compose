package com.example.apiapplication.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.apiapplication.data.model.Attendance
import com.example.apiapplication.data.model.Homework
import com.example.apiapplication.data.model.Monograph
import com.example.apiapplication.data.model.Semester

@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey val subject: String,
    val student: String,
    val category: String,
    val subjectAverage: Int,
    val subjectGrade: String,
    val subjectGpa: Double,
    val showMonoTab: String,
    val monograph: List<Monograph>,
    val attendance: List<Attendance>,
    val semesters: List<Semester>,
    val homework: List<Homework>,
    val homeworkCount: Int,
    val homeworkCompletedCount: Int,
    val homeworkCompletionRate: Int
)

@Entity(tableName = "pdfs")
data class PdfEntity(
    @PrimaryKey val id: Int,
    val filePath: String,
    val fileName: String,
    val category: String,
    val teacher: String,
    val time: String,
    val course: String,
    val createdAt: String
)

@Entity(tableName = "new_courses")
data class CourseEntity(
    @PrimaryKey val id: Int,
    val imagePath: String,
    val title: String,
    val description: String,
    val startAt: String,
    val category: String,
    val createdAt: String
)
