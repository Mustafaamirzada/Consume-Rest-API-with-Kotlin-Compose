package com.example.apiapplication.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {
    @Query("SELECT * FROM scores ORDER BY subject ASC")
    fun observeAll(): Flow<List<ScoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ScoreEntity>)

    @Query("DELETE FROM scores")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<ScoreEntity>) {
        deleteAll()
        insertAll(items)
    }
}

@Dao
interface PdfDao {
    @Query("SELECT * FROM pdfs ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PdfEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PdfEntity>)

    @Query("DELETE FROM pdfs")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<PdfEntity>) {
        deleteAll()
        insertAll(items)
    }
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM new_courses ORDER BY startAt ASC")
    fun observeAll(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CourseEntity>)

    @Query("DELETE FROM new_courses")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(items: List<CourseEntity>) {
        deleteAll()
        insertAll(items)
    }
}
