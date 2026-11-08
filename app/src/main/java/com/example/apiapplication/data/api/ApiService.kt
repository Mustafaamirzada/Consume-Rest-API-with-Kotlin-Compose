package com.example.apiapplication.data.api

import com.example.apiapplication.data.model.NewCourse
import com.example.apiapplication.data.model.Pdf
import com.example.apiapplication.data.model.Score
import retrofit2.http.GET

interface ApiService {
    @GET("scores")
    suspend fun getScores(): List<Score>

    @GET("new_courses")
    suspend fun getNewCourses(): List<NewCourse>

    @GET("pdfs")
    suspend fun getPdfs(): List<Pdf>
}
