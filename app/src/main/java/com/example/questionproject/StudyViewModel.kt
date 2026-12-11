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

@OptIn(ExperimentalCoroutinesApi::class)                                // 클래스 전체에서 flatMapLatest를 쓰므로 한 번만 선언
class StudyViewModel(app: Application) :
    AndroidViewModel(app) {  // Context가 필요해서 AndroidViewModel 사용
    private val dao = AppDatabase.get(app).questionDao()         // DB에서 DAO를 꺼낸다

    // ---------- 대과목 ----------
    val subjects: StateFlow<List<Subject>> = dao.getSubjects()  // DB의 과목 목록이 바뀔 때마다 갱신
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())  // 선택 가능한 과목 목록

    private val selectedSubjectId = MutableStateFlow<Long?>(null)       // 고른 대과목 id

    val currentSubject: StateFlow<Subject?> =
        combine(subjects, selectedSubjectId) { list, id ->
            list.firstOrNull { it.id == id } ?: list.firstOrNull()      // 못 찾으면 첫 대과목
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ---------- 소과목 ----------
    val topics: StateFlow<List<Topic>> = currentSubject
        .flatMapLatest { s ->                                           // 대과목이 바뀌면 그 대과목의 소과목으로 교체
            if (s == null) flowOf(emptyList()) else dao.getTopics(s.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val selectedTopicId = MutableStateFlow<Long?>(null)         // 고른 소과목 id, null이면 "전체"

    val currentTopic: StateFlow<Topic?> =
        combine(topics, selectedTopicId) { list, id ->
            list.firstOrNull { it.id == id }                            // 못 찾으면(전체이거나 삭제됨) null = 전체
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)


    // ---------- 문제 ----------
    val questions: StateFlow<List<Question>> =
        combine(currentSubject, currentTopic) { s, t -> s to t }        // 대과목과 소과목을 한 쌍(Pair)으로 묶는다
            .flatMapLatest { (s, t) ->                                  // (s, t)로 쌍을 풀어서 받는다
                when {
                    s == null -> flowOf(emptyList())                    // 대과목이 없으면 빈 목록
                    t == null -> dao.getBySubject(s.id)                 // 소과목 "전체"면 대과목 전체 문제
                    else -> dao.getByTopic(t.id)                        // 소과목을 골랐으면 그 소과목 문제만
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    // ---------- 대과목 동작 ----------
    fun selectSubject(id: Long) {
        selectedSubjectId.value = id
        selectedTopicId.value =
            null                                    // 대과목을 바꾸면 소과목 선택은 "전체"로 되돌린다
    }

    fun addSubject(name: String) {
        viewModelScope.launch { dao.insertSubject(Subject(name = name)) }
    }

    fun renameSubject(subject: Subject, name: String) {
        viewModelScope.launch { dao.updateSubject(subject.copy(name = name)) }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch { dao.deleteSubject(subject) }
    }

    // ---------- 소과목 동작 ----------
    fun selectTopic(id: Long?) {
        selectedTopicId.value = id
    }           // null을 넘기면 "전체"

    fun addTopic(name: String) {
        val subjectId = currentSubject.value?.id ?: return              // 대과목이 없으면 중단
        viewModelScope.launch { dao.insertTopic(Topic(subjectId = subjectId, name = name)) }
    }

    fun renameTopic(topic: Topic, name: String) {
        viewModelScope.launch { dao.updateTopic(topic.copy(name = name)) }
    }

    fun deleteTopic(topic: Topic) {
        viewModelScope.launch { dao.deleteTopic(topic) }
    }

    // ---------- 문제 동작 ----------
    fun add(question: String, answer: String) {
        val topicId = currentTopic.value?.id ?: return                  // 소과목이 선택되어 있어야 등록할 수 있다
        viewModelScope.launch {
            dao.insert(
                Question(
                    topicId = topicId,
                    question = question,
                    answer = answer
                )
            )
        }
    }

    fun updateQuestion(target: Question, question: String, answer: String) {
        viewModelScope.launch { dao.update(target.copy(question = question, answer = answer)) }
    }

    fun delete(question: Question) {
        viewModelScope.launch { dao.delete(question) }
    }
}