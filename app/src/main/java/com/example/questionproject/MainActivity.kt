package com.example.questionproject                          // 프로젝트 패키지 이름

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.questionproject.ui.theme.QuestionProjectTheme
import androidx.activity.SystemBarStyle

class MainActivity : ComponentActivity() {            // 앱의 시작 화면, ComponentActivity를 상속
    override fun onCreate(savedInstanceState: Bundle?) { // 화면이 만들어질 때 가장 먼저 호출됨
        super.onCreate(savedInstanceState)            // 부모 클래스의 기본 초기화를 먼저 실행
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(                   // 밝은 배경용 스타일: 상태바 아이콘을 어두운 색으로
                android.graphics.Color.TRANSPARENT,                  // 배경은 투명 (앱 배경이 비쳐 보인다)
                android.graphics.Color.TRANSPARENT                   // 일부 기기용 보조 색도 투명
            ),
            navigationBarStyle = SystemBarStyle.light(               // 아래쪽 내비게이션바도 같은 방식으로
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )                            // 화면을 시스템 바 영역까지 넓게 쓴다
        setContent {                                  // 여기부터 Compose로 화면을 그린다
            QuestionProjectTheme {                    // 앱 테마
                Scaffold(                             // 화면 뼈대
                    modifier = Modifier.fillMaxSize() // 화면 전체를 차지하게 한다
                ) { innerPadding ->                   // Scaffold가 계산해 준 안전 여백 (시스템 바에 안 가리게)
                    Column(Modifier.padding(innerPadding)) { // 안전 여백을 적용할 컨테이너
                        StudyApp()                    // 앞서 만든 메인 화면을 호출
                    }
                }
            }
        }
    }
}

@Composable
fun StudyApp(vm: StudyViewModel = viewModel()) {
    val screen by vm.screen.collectAsState()
    val subjects by vm.subjects.collectAsState()
    val topics by vm.topics.collectAsState()
    val current by vm.currentSubject.collectAsState()
    val filter by vm.filter.collectAsState()
    val questions by vm.questions.collectAsState()
    val cur = current

    BackHandler(enabled = screen != Screen.SUBJECTS) { vm.back() }

    val effective = if (cur == null) Screen.SUBJECTS else screen // 대과목이 선택되지 않았으면 무조건 첫 화면

    Crossfade(targetState = effective, label = "screen") { s ->   // s가 바뀔 때 이전 화면이 사라지고 새 화면이 나타난다
        when (s) {
            Screen.SUBJECTS -> SubjectScreen(
                subjects = subjects,
                onOpen = vm::openSubject,
                onAdd = vm::addSubject,
                onRename = vm::renameSubject,
                onDelete = vm::deleteSubject
            )

            Screen.TOPICS -> if (cur != null) TopicScreen(
                subject = cur, topics = topics,
                onBack = vm::back, onPick = vm::openStudy,
                onAdd = vm::addTopic, onRename = vm::renameTopic, onDelete = vm::deleteTopic
            )

            Screen.STUDY -> if (cur != null) StudyScreen(
                subject = cur,
                topics = topics,
                filter = filter,
                questions = questions,
                onBack = vm::back,
                onAdd = vm::add,
                onEdit = vm::updateQuestion,
                onDelete = vm::delete
            )
        }
    }
}

@Composable
fun NameDialog(                                             // 이름 하나를 입력받는 공용 창 (추가, 수정에 같이 사용)
    title: String,
    initial: String,                                        // 처음에 채워둘 글자
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial) }        // 입력 중인 글자
    AlertDialog(
        onDismissRequest = onDismiss,                       // 창 밖을 누르면 닫기
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                singleLine = true, label = { Text("이름") }  // 대과목, 소과목 모두에 쓰므로 "이름"으로 변경
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim()) },
                enabled = name.isNotBlank()
            ) { Text("확인") } // 빈 이름은 막는다
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } }
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,                                        // 무엇이 삭제되는지 알려주는 문장
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("삭제") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } }
    )
}

@Composable
fun EditQuestionDialog(                                     // 문제와 답을 수정하는 창
    target: Question,                                       // 수정할 문제
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var q by remember { mutableStateOf(target.question) }   // 기존 문제로 시작
    var a by remember { mutableStateOf(target.answer) }     // 기존 답으로 시작
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("문제 수정") },
        text = {
            Column {
                OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("문제") })
                OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("답") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(q.trim(), a.trim()) },
                enabled = q.isNotBlank() && a.isNotBlank()
            ) { Text("저장") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } }
    )
}