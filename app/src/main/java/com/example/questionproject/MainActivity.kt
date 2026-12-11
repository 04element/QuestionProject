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
import androidx.activity.compose.BackHandler            // 폰의 뒤로가기 버튼 처리
import androidx.compose.foundation.clickable            // 줄 전체를 눌러서 선택
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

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
fun StudyApp(vm: StudyViewModel = viewModel()) {
    val screen by vm.screen.collectAsState()               // 지금 어느 화면인지
    val subjects by vm.subjects.collectAsState()
    val topics by vm.topics.collectAsState()
    val current by vm.currentSubject.collectAsState()
    val filter by vm.filter.collectAsState()
    val questions by vm.questions.collectAsState()
    val cur = current                                      // null 검사 후 쓰기 위한 복사본

    BackHandler(enabled = screen != Screen.SUBJECTS) { vm.back() } // 첫 화면이 아니면 뒤로가기 버튼이 한 단계 앞 화면으로 돌아간다

    if (cur == null || screen == Screen.SUBJECTS) {        // 대과목이 없거나 첫 화면이면 대과목 선택 페이지
        SubjectScreen(
            subjects = subjects,
            onOpen = vm::openSubject,
            onAdd = vm::addSubject,
            onRename = vm::renameSubject,
            onDelete = vm::deleteSubject
        )
    } else if (screen == Screen.TOPICS) {                  // 소과목 선택 페이지
        TopicScreen(
            subject = cur, topics = topics,
            onBack = vm::back, onPick = vm::openStudy,
            onAdd = vm::addTopic, onRename = vm::renameTopic, onDelete = vm::deleteTopic
        )
    } else {                                               // 공부 페이지 (등록, 풀기)
        StudyScreen(
            subject = cur, topics = topics, filter = filter, questions = questions,
            onBack = vm::back, onAdd = vm::add, onEdit = vm::updateQuestion, onDelete = vm::delete
        )
    }
}

@Composable
fun NoticeCard(text: String) {                             // 눈에 띄는 안내 문구 카드
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer) // 강조 배경색
    ) {
        Text(
            text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge,    // 일반 글씨보다 큰 글씨
            color = MaterialTheme.colorScheme.onPrimaryContainer // 배경 위에서 잘 보이는 글자색
        )
    }
}

@Composable
fun ListRow(
    title: String,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,                          // 함수 타입 뒤의 ?: 없을 수도 있다는 뜻 (null이면 버튼을 안 보여줌)
    onDelete: (() -> Unit)? = null
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 8.dp), // 줄 전체가 눌린다
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (onEdit != null) TextButton(onClick = onEdit) { Text("수정") }
            if (onDelete != null) TextButton(onClick = onDelete) { Text("삭제") }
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

@Composable
fun SubjectScreen(
    subjects: List<Subject>,
    onOpen: (Long) -> Unit,
    onAdd: (String) -> Unit,
    onRename: (Subject, String) -> Unit,
    onDelete: (Subject) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }              // 추가 창 표시 여부
    var renaming by remember { mutableStateOf<Subject?>(null) }    // 이름 수정 중인 대과목 (없으면 null)
    var deleting by remember { mutableStateOf<Subject?>(null) }    // 삭제 확인 중인 대과목 (없으면 null)

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("대과목 선택", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))                             // 12dp 빈 공간
        NoticeCard(
            if (subjects.isEmpty())                                // 대과목이 없을 때와 있을 때 안내가 다르다
                "아직 대과목이 없어요.\n아래 '+ 대과목 추가' 버튼을 눌러 첫 대과목을 만들어 보세요. (예: SQLD, 정보처리기사)"
            else
                "공부할 대과목을 눌러 선택하세요.\n이름 옆의 '수정', '삭제' 버튼으로 대과목을 관리할 수 있어요."
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ 대과목 추가") }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(subjects, key = { it.id }) { s ->
                ListRow(
                    title = s.name,
                    onClick = { onOpen(s.id) },                    // 누르면 소과목 선택 페이지로
                    onEdit = { renaming = s },
                    onDelete = { deleting = s }
                )
            }
        }
    }

    if (showAdd) NameDialog("대과목 추가", "", { onAdd(it); showAdd = false }, { showAdd = false })
    renaming?.let { s ->                                           // null이 아닐 때만 실행
        NameDialog("대과목 이름 수정", s.name, { onRename(s, it); renaming = null }, { renaming = null })
    }
    deleting?.let { s ->
        ConfirmDialog(
            "대과목 삭제", "'${s.name}'과(와) 그 안의 소과목, 문제가 모두 삭제돼요.",
            { onDelete(s); deleting = null }, { deleting = null }
        )
    }
}

@Composable
fun TopicScreen(
    subject: Subject,
    topics: List<Topic>,
    onBack: () -> Unit,
    onPick: (TopicFilter) -> Unit,                                 // 누른 항목(전체, 없음, 특정 소과목)을 전달
    onAdd: (String) -> Unit,
    onRename: (Topic, String) -> Unit,
    onDelete: (Topic) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Topic?>(null) }
    var deleting by remember { mutableStateOf<Topic?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text("← 대과목 선택으로") }
        Text(subject.name, style = MaterialTheme.typography.headlineMedium)
        Text("소과목 선택", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        NoticeCard(
            "소과목은 꼭 만들지 않아도 돼요.\n" +
                    "'소과목 없음'을 누르면 소과목 없이 바로 문제를 등록하고 풀 수 있어요.\n" +
                    "'전체'는 이 대과목에 등록된 모든 문제를 보여줘요."
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { showAdd = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("+ 소과목 추가") }
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            item { ListRow("전체", onClick = { onPick(TopicFilter.All) }) } // 수정, 삭제 버튼 없이 "전체" 줄
            items(topics, key = { it.id }) { t ->
                ListRow(
                    title = t.name,
                    onClick = { onPick(TopicFilter.Specific(t.id)) },
                    onEdit = { renaming = t },
                    onDelete = { deleting = t }
                )
            }
            item { ListRow("소과목 없음", onClick = { onPick(TopicFilter.None) }) }
        }
    }

    if (showAdd) NameDialog("소과목 추가", "", { onAdd(it); showAdd = false }, { showAdd = false })
    renaming?.let { t ->
        NameDialog("소과목 이름 수정", t.name, { onRename(t, it); renaming = null }, { renaming = null })
    }
    deleting?.let { t ->
        ConfirmDialog(
            "소과목 삭제",
            "'${t.name}' 소과목만 삭제돼요.\n안에 있던 문제는 지워지지 않고 '소과목 없음'으로 옮겨져요.",
            { onDelete(t); deleting = null }, { deleting = null }
        )
    }
}

@Composable
fun StudyScreen(
    subject: Subject,
    topics: List<Topic>,
    filter: TopicFilter,
    questions: List<Question>,
    onBack: () -> Unit,
    onAdd: (String, String) -> Unit,
    onEdit: (Question, String, String) -> Unit,
    onDelete: (Question) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }                   // 0 등록, 1 풀기

    val filterName = when (filter) {                               // 지금 보고 있는 소과목 이름
        is TopicFilter.Specific -> topics.firstOrNull { it.id == filter.topicId }?.name ?: "전체"
        TopicFilter.None -> "소과목 없음"
        TopicFilter.All -> "전체"
    }
    val notice = if (filter is TopicFilter.Specific)               // 등록 화면에 보여줄 안내 문구
        "여기서 등록하는 문제는 '${subject.name} > $filterName'에 저장돼요."
    else
        "여기서 등록하는 문제는 '${subject.name}'의 '소과목 없음'에 저장돼요.\n" +
                "소과목에 넣고 싶다면 위의 '← 소과목 선택으로'를 눌러 소과목을 골라 주세요."

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text("← 소과목 선택으로") }
        Text(
            "${subject.name} > $filterName",                       // 현재 위치 표시
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge
        )
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("문제 등록") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("문제 풀기") })
        }
        if (tab == 0) RegisterScreen(questions, notice, onAdd, onEdit, onDelete)
        else PracticeScreen(questions)
    }
}

@Composable
fun RegisterScreen(
    questions: List<Question>,
    notice: String,                                                // canAdd 대신 안내 문구를 받는다
    onAdd: (String, String) -> Unit,
    onEdit: (Question, String, String) -> Unit,
    onDelete: (Question) -> Unit
) {
    var q by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Question?>(null) }

    Column(Modifier.padding(16.dp)) {
        NoticeCard(notice)                                         // 어디에 저장되는지 항상 보여준다
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = q,
            onValueChange = { q = it },
            label = { Text("문제") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = a,
            onValueChange = { a = it },
            label = { Text("답") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onAdd(q.trim(), a.trim()); q = ""; a = "" },
            enabled = q.isNotBlank() && a.isNotBlank()             // 소과목 조건이 없어졌으니 입력만 채워지면 활성화
        ) { Text("추가") }

        LazyColumn {
            items(questions, key = { it.id }) { item ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.question, Modifier.weight(1f))
                    TextButton(onClick = { editing = item }) { Text("수정") }
                    TextButton(onClick = { onDelete(item) }) { Text("삭제") }
                }
            }
        }
    }

    editing?.let { target ->
        EditQuestionDialog(
            target = target,
            onSave = { newQ, newA -> onEdit(target, newQ, newA); editing = null },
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

    if (questions.isEmpty()) {
        Column(Modifier.padding(16.dp)) {                              // 기존 Text 한 줄을 안내 카드로 교체
            NoticeCard("이곳에는 아직 문제가 없어요.\n'문제 등록' 탭에서 문제를 먼저 등록해 주세요.")
        }
        return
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