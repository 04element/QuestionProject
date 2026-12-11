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

enum class Screen { SUBJECTS, TOPICS, STUDY }        // 3개의 화면: 대과목 선택, 소과목 선택, 공부

sealed interface TopicFilter {                       // sealed: "이 중 하나만 가능"이라고 정해둔 종류
    data object All : TopicFilter                    // 전체 (대과목의 모든 문제)
    data object None : TopicFilter                   // 소과목 없음
    data class Specific(val topicId: Long) : TopicFilter // 특정 소과목 하나
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).questionDao()

    // ---------- 화면 이동 ----------
    private val _screen = MutableStateFlow(Screen.SUBJECTS)        // 앱을 처음 열면 대과목 선택 화면
    val screen: StateFlow<Screen> = _screen

    // ---------- 대과목 ----------
    val subjects: StateFlow<List<Subject>> = dao.getSubjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val selectedSubjectId = MutableStateFlow<Long?>(null)  // 고른 대과목 id (처음엔 없음)

    val currentSubject: StateFlow<Subject?> =
        combine(subjects, selectedSubjectId) { list, id ->
            list.firstOrNull { it.id == id }                       // 이제 "첫 과목 자동 선택"은 없다, 고른 것만
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ---------- 소과목 ----------
    val topics: StateFlow<List<Topic>> = currentSubject
        .flatMapLatest { s -> if (s == null) flowOf(emptyList()) else dao.getTopics(s.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val selectedFilter = MutableStateFlow<TopicFilter>(TopicFilter.All) // 고른 소과목 조건

    val filter: StateFlow<TopicFilter> =
        combine(topics, selectedFilter) { list, f ->
            if (f is TopicFilter.Specific && list.none { it.id == f.topicId }) TopicFilter.All // 고른 소과목이 삭제됐으면 "전체"로
            else f
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TopicFilter.All)

    // ---------- 문제 ----------
    val questions: StateFlow<List<Question>> =
        combine(currentSubject, filter) { s, f -> s to f }
            .flatMapLatest { (s, f) ->
                when {
                    s == null -> flowOf(emptyList())
                    f is TopicFilter.Specific -> dao.getByTopic(f.topicId)    // 소과목 하나
                    f is TopicFilter.None -> dao.getWithoutTopic(s.id)        // 소과목 없는 문제
                    else -> dao.getBySubject(s.id)                            // 전체
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- 화면 이동 동작 ----------
    fun openSubject(id: Long) {                                    // 대과목을 누르면
        selectedSubjectId.value = id
        selectedFilter.value = TopicFilter.All                     // 소과목 조건은 "전체"로 초기화
        _screen.value = Screen.TOPICS                              // 소과목 선택 화면으로
    }

    fun openStudy(f: TopicFilter) {                                // 소과목(또는 전체, 없음)을 누르면
        selectedFilter.value = f
        _screen.value = Screen.STUDY                               // 공부 화면으로
    }

    fun back() {                                                   // 뒤로 가기
        _screen.value = when (_screen.value) {
            Screen.STUDY -> Screen.TOPICS                          // 공부 -> 소과목 선택
            else -> Screen.SUBJECTS                                // 소과목 선택 -> 대과목 선택
        }
    }

    // ---------- 대과목 동작 ----------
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
    fun addTopic(name: String) {
        val subjectId = currentSubject.value?.id ?: return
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
        val subjectId = currentSubject.value?.id ?: return         // 대과목이 없으면 중단
        val topicId =
            (filter.value as? TopicFilter.Specific)?.topicId // 소과목을 골랐으면 그 id, 아니면 null (as?는 맞지 않으면 null)
        viewModelScope.launch {
            dao.insert(
                Question(
                    subjectId = subjectId,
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