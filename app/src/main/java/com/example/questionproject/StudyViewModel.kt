package com.example.questionproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(app: Application) : AndroidViewModel(app) { // Context가 필요해서 AndroidViewModel 사용
    private val dao = AppDatabase.get(app).questionDao()         // DB에서 DAO를 꺼낸다

    val subjects = listOf("SQLD", "정보처리기사")                 // 선택 가능한 과목 목록

    private val _subject = MutableStateFlow("SQLD")      // 선택된 과목 (ViewModel 안에서만 수정 가능)
    val subject: StateFlow<String> = _subject                    // 화면에는 읽기 전용으로 공개

    @OptIn(ExperimentalCoroutinesApi::class)                     // flatMapLatest가 실험 기능이라 필요한 표시
    val questions: StateFlow<List<Question>> = _subject
        .flatMapLatest { dao.getBySubject(it) }                  // 과목이 바뀔 때마다 이전 조회를 버리고 새 과목으로 조회
        .stateIn(
            viewModelScope,                                      // ViewModel이 살아있는 동안 동작
            SharingStarted.WhileSubscribed(5000),                // 화면이 구독 중일 때만 동작 (5초 여유로 화면 회전 대응)
            emptyList()                                          // 첫 값은 빈 목록
        )

    fun selectSubject(name: String) { _subject.value = name }    // 과목 변경

    fun add(question: String, answer: String) {
        viewModelScope.launch {                                  // 코루틴 시작 (suspend 함수 호출용)
            dao.insert(Question(subject = _subject.value, question = question, answer = answer))
        }
    }

    fun delete(question: Question) {
        viewModelScope.launch { dao.delete(question) }
    }
}