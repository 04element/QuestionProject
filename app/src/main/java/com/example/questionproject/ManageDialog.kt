package com.example.questionproject

enum class ManageDialog {                   // enum: 정해진 값 중 하나만 가질 수 있는 타입
    ADD_SUBJECT, RENAME_SUBJECT, DELETE_SUBJECT,   // 대과목 추가, 수정, 삭제 창
    ADD_TOPIC, RENAME_TOPIC, DELETE_TOPIC          // 소과목 추가, 수정, 삭제 창
}