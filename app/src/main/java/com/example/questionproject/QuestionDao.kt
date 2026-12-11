package com.example.questionproject

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    // ---- 대과목 (그대로) ----
    @Query("SELECT * FROM subjects ORDER BY id")
    fun getSubjects(): Flow<List<Subject>>

    @Insert
    suspend fun insertSubject(subject: Subject)

    @Update
    suspend fun updateSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    // ---- 소과목 (그대로) ----
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY id")
    fun getTopics(subjectId: Long): Flow<List<Topic>>

    @Insert
    suspend fun insertTopic(topic: Topic)

    @Update
    suspend fun updateTopic(topic: Topic)

    @Delete
    suspend fun deleteTopic(topic: Topic)

    // ---- 문제 ----
    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY date")  // 대과목 전체 문제 (이제 JOIN 없이 subjectId로 바로 조회)
    fun getBySubject(subjectId: Long): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY date")      // 소과목 하나의 문제
    fun getByTopic(topicId: Long): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId AND topicId IS NULL ORDER BY date") // 소과목 없는 문제 (SQL에서 null 비교는 = 가 아니라 IS NULL)
    fun getWithoutTopic(subjectId: Long): Flow<List<Question>>

    @Insert
    suspend fun insert(question: Question)

    @Update
    suspend fun update(question: Question)

    @Delete
    suspend fun delete(question: Question)
}