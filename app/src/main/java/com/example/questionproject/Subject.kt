package com.example.questionproject

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "subjects")             // 과목 테이블
data class Subject(
    @PrimaryKey(autoGenerate = true)        // id 자동 부여
    val id: Long = 0,
    val name: String                        // 과목 이름 (사용자가 직접 입력)
)