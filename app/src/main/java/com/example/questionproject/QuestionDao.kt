package com.example.questionproject

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao                                        // Room에게 "DB 접근 규칙을 적은 인터페이스"라고 알린다
interface QuestionDao {
    @Query("SELECT * FROM subjects ORDER BY id")   // 과목 전체를 추가한 순서대로 조회
    fun getSubjects(): Flow<List<Subject>>

    @Insert
    suspend fun insertSubject(subject: Subject)    // 과목 추가

    @Update                                        // id가 같은 행을 찾아 내용을 덮어쓴다
    suspend fun updateSubject(subject: Subject)    // 과목 이름 수정

    @Delete
    suspend fun deleteSubject(subject: Subject)    // 과목 삭제 (문제도 CASCADE로 함께 삭제)

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY date") // 과목 id로 문제 조회
    fun getBySubject(subjectId: Long): Flow<List<Question>>                   // Flow라서 데이터가 바뀌면 자동으로 새 목록이 흘러온다

    @Insert                                 // 새 행 추가
    suspend fun insert(question: Question)  // DB 작업은 오래 걸릴 수 있어 suspend(코루틴)로 만든다

    @Update
    suspend fun update(question: Question)         // 문제 수정

    @Delete                                 // 행 삭제 (id가 같은 행을 지운다)
    suspend fun delete(question: Question)
}