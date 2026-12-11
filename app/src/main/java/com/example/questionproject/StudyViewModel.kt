package com.example.questionproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyViewModel(app: Application) :
    AndroidViewModel(app) { // Context가 필요해서 AndroidViewModel 사용
    private val dao = AppDatabase.get(app).questionDao()         // DB에서 DAO를 꺼낸다

    val subjects: StateFlow<List<Subject>> = dao.getSubjects()          // DB의 과목 목록이 바뀔 때마다 갱신
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )                 // 선택 가능한 과목 목록

    private val selectedId = MutableStateFlow<Long?>(null)              // 사용자가 고른 과목 id (처음엔 없음)

    val currentSubject: StateFlow<Subject?> =
        combine(subjects, selectedId) { list, id ->                     // 과목 목록과 선택 id를 합쳐서
            list.firstOrNull { it.id == id }
                ?: list.firstOrNull()      // 선택한 과목을 찾고, 없으면 첫 과목, 과목이 없으면 null
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val questions: StateFlow<List<Question>> = currentSubject
        .flatMapLatest { s ->                                           // 과목이 바뀌면 이전 조회를 버리고 새로 조회
            if (s == null) flowOf(emptyList())                          // 과목이 없으면 빈 목록
            else dao.getBySubject(s.id)                                 // 있으면 그 과목의 문제 조회
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSubject(id: Long) {
        selectedId.value = id
    }               // 과목 선택

    fun addSubject(name: String) {
        viewModelScope.launch { dao.insertSubject(Subject(name = name)) }
    }

    fun renameSubject(subject: Subject, name: String) {
        viewModelScope.launch { dao.updateSubject(subject.copy(name = name)) } // copy: 이름만 바꾼 새 객체를 만든다
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch { dao.deleteSubject(subject) }
    }

    fun add(question: String, answer: String) {
        val subjectId =
            currentSubject.value?.id ?: return              // 선택된 과목이 없으면 아무것도 하지 않고 끝낸다
        viewModelScope.launch {
            dao.insert(Question(subjectId = subjectId, question = question, answer = answer))
        }
    }

    fun updateQuestion(target: Question, question: String, answer: String) {
        viewModelScope.launch {
            dao.update(target.copy(question = question, answer = answer)) // id와 과목은 그대로, 내용만 교체
        }
    }

    fun delete(question: Question) {
        viewModelScope.launch { dao.delete(question) }
    }
}