package com.example.questionproject

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(                                   // 규칙 1: 문제는 반드시 어느 대과목에 속한다
            entity = Subject::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE             // 대과목이 지워지면 그 문제도 같이 지운다
        ),
        ForeignKey(                                   // 규칙 2: 문제는 소과목에 속할 수도 있다
            entity = Topic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.SET_NULL            // 소과목이 지워지면 문제는 지우지 않고 topicId만 비운다(= 소과목 없음)
        )
    ],
    indices = [Index("subjectId"), Index("topicId")]  // 두 열 모두 검색이 빠르도록 인덱스
)
data class Question(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,                              // 소속 대과목 (항상 있음)
    val topicId: Long? = null,                        // 소속 소과목, Long? 이므로 null(없음)이 가능하다
    val question: String,
    val answer: String,
    val date: Long = System.currentTimeMillis()
)