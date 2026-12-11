package com.example.questionproject

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao                                        // Room에게 "DB 접근 규칙을 적은 인터페이스"라고 알린다
interface QuestionDao {
    // ---- 대과목 (그대로) ----
    @Query("SELECT * FROM subjects ORDER BY id")   // 과목 전체를 추가한 순서대로 조회
    fun getSubjects(): Flow<List<Subject>>
    @Insert suspend fun insertSubject(subject: Subject)    // 과목 추가
    @Update suspend fun updateSubject(subject: Subject)    // 과목 이름 수정
    @Delete suspend fun deleteSubject(subject: Subject)    // 과목 삭제 (문제도 CASCADE로 함께 삭제)

    // ---- 소과목 (새로 추가) ----
    @Query("SELECT * FROM topics WHERE subjectId = :subjectId ORDER BY id") // 선택한 대과목의 소과목들
    fun getTopics(subjectId: Long): Flow<List<Topic>>
    @Insert suspend fun insertTopic(topic: Topic)
    @Update // id가 같은 행을 찾아 내용을 덮어쓴다
    suspend fun updateTopic(topic: Topic)
    @Delete suspend fun deleteTopic(topic: Topic)

    // ---- 문제 ----
    // 과목 id로 문제 조회
    @Query("""
        SELECT questions.* FROM questions
        INNER JOIN topics ON questions.topicId = topics.id
        WHERE topics.subjectId = :subjectId
        ORDER BY questions.date
    """)                   // 대과목 전체 문제: 문제와 소과목을 id로 이어붙여(JOIN) 대과목 기준으로 거른다
    fun getBySubject(subjectId: Long): Flow<List<Question>> // Flow라서 데이터가 바뀌면 자동으로 새 목록이 흘러온다

    @Query("SELECT * FROM questions WHERE topicId = :topicId ORDER BY date") // 소과목 하나의 문제
    fun getByTopic(topicId: Long): Flow<List<Question>>
    @Insert                                 // 새 행 추가
    suspend fun insert(question: Question)  // DB 작업은 오래 걸릴 수 있어 suspend(코루틴)로 만든다
    @Update suspend fun update(question: Question)         // 문제 수정
    @Delete                                 // 행 삭제 (id가 같은 행을 지운다)
    suspend fun delete(question: Question)
}