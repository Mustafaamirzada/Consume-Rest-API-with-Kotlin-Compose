package com.example.apiapplication.data.repository

import com.example.apiapplication.data.api.ApiClient
import com.example.apiapplication.data.db.AppDatabase
import com.example.apiapplication.data.db.CourseEntity
import com.example.apiapplication.data.db.PdfEntity
import com.example.apiapplication.data.db.ScoreEntity
import com.example.apiapplication.data.model.NewCourse
import com.example.apiapplication.data.model.Pdf
import com.example.apiapplication.data.model.Score
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    private val api = ApiClient.api

    val scores: Flow<List<ScoreEntity>> = db.scoreDao().observeAll()
    val pdfs: Flow<List<PdfEntity>> = db.pdfDao().observeAll()
    val courses: Flow<List<CourseEntity>> = db.courseDao().observeAll()

    suspend fun syncScores() {
        val remote = api.getScores()
        db.scoreDao().replaceAll(remote.map { it.toEntity() })
    }

    suspend fun syncPdfs() {
        val remote = api.getPdfs()
        db.pdfDao().replaceAll(remote.map { it.toEntity() })
    }

    suspend fun syncCourses() {
        val remote = api.getNewCourses()
        db.courseDao().replaceAll(remote.map { it.toEntity() })
    }

    suspend fun syncAll() {
        syncScores()
        syncPdfs()
        syncCourses()
    }
}

private fun Score.toEntity() = ScoreEntity(
    subject = subject,
    student = student,
    category = category,
    subjectAverage = subject_average,
    subjectGrade = subject_grade,
    subjectGpa = subject_gpa,
    showMonoTab = ShowMonoTab,
    monograph = monograph,
    attendance = attendance,
    semesters = semesters,
    homework = homework,
    homeworkCount = homework_count,
    homeworkCompletedCount = homework_completed_count,
    homeworkCompletionRate = homework_completion_rate
)

private fun Pdf.toEntity() = PdfEntity(
    id = id,
    filePath = file_path,
    fileName = file_name,
    category = category,
    teacher = teacher,
    time = time,
    course = course,
    createdAt = created_at
)

private fun NewCourse.toEntity() = CourseEntity(
    id = id,
    imagePath = image_path,
    title = title,
    description = description,
    startAt = start_at,
    category = category,
    createdAt = created_at
)
