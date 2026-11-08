package com.example.apiapplication.data.db

import androidx.room.TypeConverter
import com.example.apiapplication.data.model.Attendance
import com.example.apiapplication.data.model.Homework
import com.example.apiapplication.data.model.Monograph
import com.example.apiapplication.data.model.Semester
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()

    private inline fun <reified T> toJson(list: List<T>): String =
        gson.toJson(list)

    private inline fun <reified T> fromJson(json: String): List<T> =
        gson.fromJson(json, TypeToken.getParameterized(List::class.java, T::class.java).type)
            ?: emptyList()

    @TypeConverter
    fun monographsToJson(list: List<Monograph>): String = toJson(list)

    @TypeConverter
    fun jsonToMonographs(json: String): List<Monograph> = fromJson(json)

    @TypeConverter
    fun attendanceToJson(list: List<Attendance>): String = toJson(list)

    @TypeConverter
    fun jsonToAttendance(json: String): List<Attendance> = fromJson(json)

    @TypeConverter
    fun semestersToJson(list: List<Semester>): String = toJson(list)

    @TypeConverter
    fun jsonToSemesters(json: String): List<Semester> = fromJson(json)

    @TypeConverter
    fun homeworkToJson(list: List<Homework>): String = toJson(list)

    @TypeConverter
    fun jsonToHomework(json: String): List<Homework> = fromJson(json)
}
