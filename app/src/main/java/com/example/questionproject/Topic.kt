package com.example.questionproject

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "topics",                   // 소과목 테이블
    foreignKeys = [ForeignKey(
        entity = Subject::class,            // 부모: 대과목
        parentColumns = ["id"],
        childColumns = ["subjectId"],       // 소과목이 어느 대과목에 속하는지
        onDelete = ForeignKey.CASCADE       // 대과목이 지워지면 소과목도 같이 지운다
    )],
    indices = [Index("subjectId")]
)
data class Topic(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectId: Long,                    // 소속 대과목의 id
    val name: String                        // 소과목 이름
)
