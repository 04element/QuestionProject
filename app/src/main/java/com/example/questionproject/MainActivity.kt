package com.example.questionproject                          // 프로젝트 패키지 이름

import android.os.Bundle                              // onCreate가 받는 상태 저장용 객체
import androidx.activity.ComponentActivity            // Compose 화면을 담는 기본 Activity
import androidx.activity.compose.setContent           // Activity 안에 Compose UI를 넣는 함수
import androidx.activity.enableEdgeToEdge             // 상태바/내비게이션바 뒤까지 화면을 확장
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize // 화면 전체 크기를 채우는 Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding     // 여백을 주는 Modifier
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.key
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold            // 기본 화면 뼈대 (시스템 바 영역 계산에 편리)
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier                   // 크기와 여백 등 UI 속성을 붙이는 도구
import androidx.compose.ui.unit.dp
import com.example.questionproject.ui.theme.QuestionProjectTheme
import androidx.lifecycle.viewmodel.compose.viewModel   // StudyApp의 viewModel() 함수, 이게 없으면 "Unresolved reference" 에러
import androidx.compose.material3.TextButton            // RegisterScreen의 "삭제" 버튼
import androidx.compose.foundation.lazy.items           // LazyColumn 안의 items(...) 함수
import androidx.compose.runtime.getValue                // `by`로 State를 읽는 문법에 필요
import androidx.compose.runtime.setValue                // `var ... by`로 State를 수정하는 문법에 필요

class MainActivity : ComponentActivity() {            // 앱의 시작 화면, ComponentActivity를 상속
    override fun onCreate(savedInstanceState: Bundle?) { // 화면이 만들어질 때 가장 먼저 호출됨
        super.onCreate(savedInstanceState)            // 부모 클래스의 기본 초기화를 먼저 실행
        enableEdgeToEdge()                            // 화면을 시스템 바 영역까지 넓게 쓴다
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
fun StudyApp(vm: StudyViewModel = viewModel()) {            // viewModel()이 ViewModel을 만들어 주고 화면 회전에도 유지한다
    var tab by remember { mutableIntStateOf(0) }            // 현재 탭 번호 (0 등록, 1 풀기), 값이 바뀌면 화면 재구성
    val subjects by vm.subjects.collectAsState()            // Flow를 Compose State로 변환, 값이 바뀌면 화면이 갱신
    val topics by vm.topics.collectAsState()                // 소과목 목록
    val current by vm.currentSubject.collectAsState()
    val currentTopic by vm.currentTopic.collectAsState()    // 선택된 소과목 (null이면 전체)
    val questions by vm.questions.collectAsState()
    val cur = current                                       // null 검사 후 쓰기 위한 복사본
    val topic = currentTopic
    var dialog by remember { mutableStateOf<ManageDialog?>(null) } // 지금 열린 창 (없으면 null)

    Column {
        LazyRow(Modifier.padding(8.dp)) {                   // 대과목 칩
            items(subjects, key = { it.id }) { s ->
                FilterChip(
                    selected = s.id == cur?.id,             // 현재 과목이면 강조
                    onClick = { vm.selectSubject(s.id) },   // 누르면 과목 변경
                    label = { Text(s.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {  // 과목 관리 버튼 줄
            Text("대과목", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = { dialog = ManageDialog.ADD_SUBJECT }) { Text("추가") }
            TextButton(
                onClick = { dialog = ManageDialog.RENAME_SUBJECT },
                enabled = cur != null
            ) { Text("수정") }
            TextButton(
                onClick = { dialog = ManageDialog.DELETE_SUBJECT },
                enabled = cur != null
            ) { Text("삭제") }
        }

        LazyRow(Modifier.padding(8.dp)) {                   // 소과목 칩
            item {                                          // 목록 맨 앞에 고정으로 "전체" 칩 하나
                FilterChip(
                    selected = topic == null,               // 소과목을 안 골랐으면 "전체"가 선택된 상태
                    onClick = { vm.selectTopic(null) },
                    label = { Text("전체") },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
            items(topics, key = { it.id }) { t ->
                FilterChip(
                    selected = t.id == topic?.id,
                    onClick = { vm.selectTopic(t.id) },
                    label = { Text(t.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("소과목", style = MaterialTheme.typography.labelLarge)
            TextButton(onClick = { dialog = ManageDialog.ADD_TOPIC }, enabled = cur != null) {
                Text(
                    "추가"
                )
            }
            TextButton(
                onClick = { dialog = ManageDialog.RENAME_TOPIC },
                enabled = topic != null
            ) { Text("수정") } // "전체"일 때는 수정할 대상이 없다
            TextButton(
                onClick = { dialog = ManageDialog.DELETE_TOPIC },
                enabled = topic != null
            ) { Text("삭제") }
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("문제 등록") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("문제 풀기") })
        }
        if (cur == null) {
            Text("대과목을 먼저 추가해 주세요", Modifier.padding(16.dp))
        } else {
            key(cur.id, topic?.id) {                        // 대과목이나 소과목이 바뀌면 아래 화면 상태를 초기화
                if (tab == 0) RegisterScreen(
                    questions = questions,
                    canAdd = topic != null,                 // 소과목을 골랐을 때만 문제 등록 가능
                    onAdd = vm::add, onEdit = vm::updateQuestion, onDelete = vm::delete
                )
                else PracticeScreen(questions)
            }
        }
    }

    when (dialog) {                                         // 열린 창 종류에 맞는 창을 그린다
        ManageDialog.ADD_SUBJECT -> NameDialog(
            "대과목 추가", "",
            { vm.addSubject(it); dialog = null }, { dialog = null })

        ManageDialog.RENAME_SUBJECT -> if (cur != null) NameDialog(
            "대과목 이름 수정", cur.name,
            { vm.renameSubject(cur, it); dialog = null }, { dialog = null })

        ManageDialog.DELETE_SUBJECT -> if (cur != null) ConfirmDialog(
            "대과목 삭제", "'${cur.name}'과(와) 그 안의 소과목, 문제가 모두 삭제돼요.",
            { vm.deleteSubject(cur); dialog = null }, { dialog = null })

        ManageDialog.ADD_TOPIC -> NameDialog(
            "소과목 추가", "",
            { vm.addTopic(it); dialog = null }, { dialog = null })

        ManageDialog.RENAME_TOPIC -> if (topic != null) NameDialog(
            "소과목 이름 수정", topic.name,
            { vm.renameTopic(topic, it); dialog = null }, { dialog = null })

        ManageDialog.DELETE_TOPIC -> if (topic != null) ConfirmDialog(
            "소과목 삭제", "'${topic.name}'과(와) 그 안의 문제가 모두 삭제돼요.",
            { vm.deleteTopic(topic); dialog = null }, { dialog = null })

        else -> {}                                          // null이면 아무 창도 그리지 않는다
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

@Composable
fun RegisterScreen(
    questions: List<Question>,
    canAdd: Boolean,                                        // 새로 추가: 문제 등록 가능 여부 (소과목이 선택된 경우)
    onAdd: (String, String) -> Unit,                        // 문제와 답을 받아 저장하는 함수
    onEdit: (Question, String, String) -> Unit,             // 새로 추가: 수정할 문제, 새 문제, 새 답
    onDelete: (Question) -> Unit
) {
    var q by remember { mutableStateOf("") }                // 문제 입력칸의 현재 글자
    var a by remember { mutableStateOf("") }                // 답 입력칸의 현재 글자
    var editing by remember { mutableStateOf<Question?>(null) } // 지금 수정 중인 문제 (없으면 null)

    Column(Modifier.padding(16.dp)) {
        if (!canAdd) {                                      // 등록할 수 없는 상태면 이유를 알려준다
            Text("문제를 등록하려면 소과목을 먼저 선택하거나 추가해 주세요", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedTextField(
            value = q, onValueChange = { q = it },          // 글자를 칠 때마다 상태 갱신
            label = { Text("문제") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = a, onValueChange = { a = it },
            label = { Text("답") }, modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onAdd(q.trim(), a.trim()); q = ""; a = "" },
            enabled = canAdd && q.isNotBlank() && a.isNotBlank() // 소과목이 선택된 경우에만 활성화
        ) { Text("추가") }

        LazyColumn {                                        // 긴 목록은 화면에 보이는 것만 그린다
            items(questions, key = { it.id }) { item ->     // key로 항목을 구분해야 삭제 시 깜빡임이 줄어든다
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.question, Modifier.weight(1f)) // 남는 가로 공간을 차지
                    TextButton(onClick = { editing = item }) { Text("수정") } // 누르면 수정 창이 뜨도록 상태에 저장
                    TextButton(onClick = { onDelete(item) }) { Text("삭제") }
                }
            }
        }
    }

    editing?.let { target ->                                // editing이 null이 아닐 때만 실행
        EditQuestionDialog(
            target = target,
            onSave = { newQ, newA -> onEdit(target, newQ, newA); editing = null }, // 저장하고 창 닫기
            onDismiss = { editing = null }
        )
    }
}

@Composable
fun PracticeScreen(questions: List<Question>) {
    var order by remember(questions) { mutableStateOf(questions.shuffled()) } // 문제 목록이 바뀔 때마다 새로 섞는다, shuffled()는 순서를 무작위로 섞은 새 목록을 만든다
    var index by remember(questions) { mutableIntStateOf(0) }  // 섞인 목록에서 몇 번째인지
    var input by remember { mutableStateOf("") }            // 내가 입력한 답
    var result by remember { mutableStateOf<Boolean?>(null) } // null 확인 전, true 정답, false 오답

    if (questions.isEmpty()) {                              // 문제가 없으면 안내만 보여준다
        Text("등록된 문제가 없어요", Modifier.padding(16.dp))
        return                                              // 아래 코드는 실행하지 않는다
    }

    val current = order[index % order.size]                 // 섞인 순서대로 문제를 꺼낸다

    Column(Modifier.padding(16.dp)) {
        Text(current.question, style = MaterialTheme.typography.titleMedium) // 문제 표시
        OutlinedTextField(
            value = input, onValueChange = { input = it },
            label = { Text("답 입력") }, modifier = Modifier.fillMaxWidth(),
            enabled = result == null                        // 확인 후에는 입력 잠금
        )
        if (result == null) {                               // 아직 확인 전이면 "정답 확인" 버튼
            Button(onClick = {
                result = input.trim()
                    .equals(current.answer.trim(), ignoreCase = true) // 공백 제거, 대소문자 무시하고 비교
            }) { Text("정답 확인") }
        } else {                                            // 확인 후에는 결과와 "다음" 버튼
            Text(if (result == true) "정답!" else "오답! 정답: ${current.answer}") // 틀리면 정답을 보여준다
            Button(onClick = {
                if (index + 1 >= order.size) {              // 마지막 문제까지 다 풀었으면
                    order = questions.shuffled()            // 새로 섞고
                    index = 0                               // 처음부터 다시 시작
                } else {
                    index++                                 // 아니면 다음 문제로
                }
                input = ""
                result = null
            }) { Text("다음 문제") }
        }
    }
}