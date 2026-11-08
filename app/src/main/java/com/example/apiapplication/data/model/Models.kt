package com.example.apiapplication.data.model

data class ScoresResponse(
    val scores: List<Score>
)

data class Score(
    val subject: String,
    val student: String,
    val category: String,
    val subject_average: Int = 0,
    val subject_grade: String = "",
    val subject_gpa: Double = 0.0,
    val ShowMonoTab: String = "",
    val monograph: List<Monograph> = emptyList(),
    val attendance: List<Attendance> = emptyList(),
    val semesters: List<Semester> = emptyList(),
    val homework: List<Homework> = emptyList(),
    val homework_count: Int = 0,
    val homework_completed_count: Int = 0,
    val homework_completion_rate: Int = 0
)

data class Monograph(
    val id: Int,
    val title: String,
    val nic: String,
    val amount: Int,
    val status: String,
    val student_id: Int,
    val created_at: String
)

data class Attendance(
    val id: Int,
    val student_id: Int,
    val month: String,
    val attendees: String?,
    val subject: String,
    val teacher: String,
    val time: String,
    val created_at: String,
    val name: String
)

data class Semester(
    val semester_name: String,
    val semester_avg: Int,
    val semester_grade: String,
    val scores: List<SemesterScore> = emptyList()
)

data class SemesterScore(
    val id: Int,
    val semester: String,
    val chance: String,
    val score: String,
    val subject: String,
    val teacher: String,
    val time: String,
    val category: String,
    val student_id: Int,
    val created_at: String
)

data class Homework(
    val id: Int,
    val student_id: Int,
    val note: String,
    val is_completed: Boolean,
    val created_at: String
)

data class NewCourse(
    val id: Int,
    val image_path: String,
    val title: String,
    val description: String,
    val start_at: String,
    val category: String,
    val created_at: String
)

data class Pdf(
    val id: Int,
    val file_path: String,
    val file_name: String,
    val category: String,
    val teacher: String,
    val time: String,
    val course: String,
    val created_at: String
)
