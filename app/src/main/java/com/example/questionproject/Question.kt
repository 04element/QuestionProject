package com.example.questionproject

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "questions")            // 이 클래스를 DB 테이블(questions)로 만든다
data class Question(
    @PrimaryKey(autoGenerate = true)        // id를 Room이 1, 2, 3... 자동으로 붙인다
    val id: Long = 0,                       // 0이면 "아직 저장 전"이라는 뜻, 저장 때 Room이 새 값을 넣는다
    val subject: String,                    // 과목 이름 ("SQLD" 또는 "정보처리기사")
    val question: String,                   // 문제 내용
    val answer: String,                     // 정답
    val date: Long = System.currentTimeMillis() // 등록 시각, 등록한 순서대로 정렬할 때 쓴다
)
