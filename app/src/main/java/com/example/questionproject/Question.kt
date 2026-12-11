package com.example.questionproject

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "questions",
    foreignKeys = [ForeignKey(              // "이 문제는 어느 과목에 속한다"는 연결 규칙
        entity = Subject::class,            // 부모 테이블: 과목
        parentColumns = ["id"],             // 부모의 id 열과
        childColumns = ["subjectId"],       // 내 subjectId 열을 연결
        onDelete = ForeignKey.CASCADE       // 과목이 지워지면 그 과목의 문제도 같이 지운다
    )],
    indices = [Index("subjectId")]          // subjectId로 찾을 때 빠르게 (외래키에는 보통 같이 붙인다)
)
data class Question(
    @PrimaryKey(autoGenerate = true)        // id를 Room이 1, 2, 3... 자동으로 붙인다
    val id: Long = 0,                       // 0이면 "아직 저장 전"이라는 뜻, 저장 때 Room이 새 값을 넣는다
    val subjectId: Long,                      // 기존 subject(String) 대신 과목의 id를 저장
    val question: String,                   // 문제 내용
    val answer: String,                     // 정답
    val date: Long = System.currentTimeMillis() // 등록 시각, 등록한 순서대로 정렬할 때 쓴다
)
