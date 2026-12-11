package com.example.questionproject

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao                                        // Room에게 "DB 접근 규칙을 적은 인터페이스"라고 알린다
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE subject = :subject ORDER BY date") // 선택한 과목만 등록순으로 조회
    fun getBySubject(subject: String): Flow<List<Question>>                   // Flow라서 데이터가 바뀌면 자동으로 새 목록이 흘러온다

    @Insert                                 // 새 행 추가
    suspend fun insert(question: Question)  // DB 작업은 오래 걸릴 수 있어 suspend(코루틴)로 만든다

    @Delete                                 // 행 삭제 (id가 같은 행을 지운다)
    suspend fun delete(question: Question)
}