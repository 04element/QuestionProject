package com.example.questionproject

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

// ================= 대과목 선택 =================
@Composable
fun SubjectScreen(
    subjects: List<Subject>,
    onOpen: (Long) -> Unit,
    onAdd: (String) -> Unit,
    onRename: (Subject, String) -> Unit,
    onDelete: (Subject) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Subject?>(null) }
    var deleting by remember { mutableStateOf<Subject?>(null) }

    Box(Modifier.fillMaxSize()) {                             // Box: 겹쳐 쌓는 레이아웃 (목록 위에 추가 버튼을 띄우기 위해)
        Column(Modifier.fillMaxSize()) {
            ScreenHeader("대과목", "공부할 과목을 골라 보세요")
            NoticeCard(
                text = if (subjects.isEmpty())
                    "아직 대과목이 없어요.\n오른쪽 아래 '대과목 추가' 버튼으로 첫 대과목을 만들어 보세요. (예: SQLD, 정보처리기사)"
                else
                    "공부할 대과목을 눌러 선택하세요.\n연필 버튼으로 이름을 바꾸고, 휴지통 버튼으로 삭제할 수 있어요.",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (subjects.isEmpty()) {
                EmptyState("아직 대과목이 없어요", "첫 대과목을 만들면 여기에 나타나요", Modifier.padding(top = 32.dp))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 96.dp
                    ), // 아래 96dp는 추가 버튼에 가려지지 않게
                    verticalArrangement = Arrangement.spacedBy(8.dp) // 카드 사이 간격
                ) {
                    items(subjects, key = { it.id }) { s ->
                        ItemCard(
                            title = s.name,
                            leading = s.name.take(1),         // 이름의 첫 글자를 동그라미에 표시
                            onClick = { onOpen(s.id) },
                            onEdit = { renaming = s },
                            onDelete = { deleting = s }
                        )
                    }
                }
            }
        }
        ExtendedFloatingActionButton(                         // 글자가 붙은 둥둥 떠 있는 추가 버튼
            onClick = { showAdd = true },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("대과목 추가") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp) // 오른쪽 아래에 고정
        )
    }

    if (showAdd) NameDialog("대과목 추가", "", { onAdd(it); showAdd = false }, { showAdd = false })
    renaming?.let { s ->
        NameDialog("대과목 이름 수정", s.name, { onRename(s, it); renaming = null }, { renaming = null })
    }
    deleting?.let { s ->
        ConfirmDialog(
            "대과목 삭제", "'${s.name}'과(와) 그 안의 소과목, 문제가 모두 삭제돼요.",
            { onDelete(s); deleting = null }, { deleting = null }
        )
    }
}

// ================= 소과목 선택 =================
@Composable
fun TopicScreen(
    subject: Subject,
    topics: List<Topic>,
    onBack: () -> Unit,
    onPick: (TopicFilter) -> Unit,
    onAdd: (String) -> Unit,
    onRename: (Topic, String) -> Unit,
    onDelete: (Topic) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf<Topic?>(null) }
    var deleting by remember { mutableStateOf<Topic?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ScreenHeader(subject.name, "소과목을 골라 주세요", onBack = onBack) // 대과목 이름이 제목, 뒤로가기 화살표 포함
            NoticeCard(
                text = "소과목은 꼭 만들지 않아도 돼요.\n" +
                        "'소과목 없음'을 누르면 소과목 없이 바로 문제를 등록하고 풀 수 있어요.\n" +
                        "'전체'는 이 대과목의 모든 문제를 보여줘요.",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {                                        // 맨 위: 전체
                    ItemCard(
                        "전체",
                        "📖",
                        { onPick(TopicFilter.All) },
                        subtitle = "이 대과목의 모든 문제",
                        tonal = true
                    )
                }
                items(topics, key = { it.id }) { t ->         // 내가 만든 소과목들
                    ItemCard(
                        title = t.name,
                        leading = t.name.take(1),
                        onClick = { onPick(TopicFilter.Specific(t.id)) },
                        onEdit = { renaming = t },
                        onDelete = { deleting = t }
                    )
                }
                item {                                        // 맨 아래: 소과목 없음
                    ItemCard(
                        "소과목 없음",
                        "📂",
                        { onPick(TopicFilter.None) },
                        subtitle = "소과목에 속하지 않은 문제",
                        tonal = true
                    )
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { showAdd = true },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("소과목 추가") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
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

// ================= 공부 화면 (등록, 풀기 탭) =================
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
    var tab by remember { mutableIntStateOf(0) }              // 0 등록, 1 풀기

    val filterName = when (filter) {                          // 지금 보고 있는 소과목 이름
        is TopicFilter.Specific -> topics.firstOrNull { it.id == filter.topicId }?.name ?: "전체"
        TopicFilter.None -> "소과목 없음"
        TopicFilter.All -> "전체"
    }
    val notice = if (filter is TopicFilter.Specific)          // 등록 탭 안내 문구
        "여기서 등록하는 문제는 '${subject.name} > $filterName'에 저장돼요."
    else
        "여기서 등록하는 문제는 '${subject.name}'의 '소과목 없음'에 저장돼요.\n" +
                "소과목에 넣고 싶다면 왼쪽 위 화살표로 돌아가 소과목을 골라 주세요."

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(subject.name, filterName, onBack = onBack)
        TabRow(
            selectedTabIndex = tab,
            containerColor = Color.Transparent
        ) { // 배경을 투명하게 해서 화면과 어우러지게
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("문제 등록") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("문제 풀기") })
        }
        if (tab == 0) RegisterScreen(questions, notice, onAdd, onEdit, onDelete)
        else PracticeScreen(questions)
    }
}

// ================= 문제 등록 =================
@Composable
fun RegisterScreen(
    questions: List<Question>,
    notice: String,
    onAdd: (String, String) -> Unit,
    onEdit: (Question, String, String) -> Unit,
    onDelete: (Question) -> Unit
) {
    var q by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Question?>(null) }
    var deleting by remember { mutableStateOf<Question?>(null) } // 삭제 확인 중인 문제

    LazyColumn(                                               // 화면 전체를 하나의 목록으로 만들어 키보드가 올라와도 스크롤된다
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { NoticeCard(notice) }
        item {                                                // 입력 카드
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "새 문제 등록",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = q, onValueChange = { q = it },
                        label = { Text("문제") }, minLines = 2, // 처음부터 2줄 높이
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = a, onValueChange = { a = it },
                        label = { Text("답") }, singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onAdd(q.trim(), a.trim()); q = ""; a = "" },
                        enabled = q.isNotBlank() && a.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("문제 추가")
                    }
                }
            }
        }
        item {
            Text(
                "등록된 문제 ${questions.size}개",
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold
            )
        }
        if (questions.isEmpty()) {
            item { EmptyState("아직 문제가 없어요", "위 입력창에 문제와 답을 적고 추가해 보세요") }
        }
        items(questions, key = { it.id }) { item ->           // 등록된 문제 카드들
            ElevatedCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.question, style = MaterialTheme.typography.bodyLarge,
                            maxLines = 3, overflow = TextOverflow.Ellipsis // 길면 3줄까지만 보이고 ... 처리
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "정답  ${item.answer}", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { editing = item }) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "수정",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { deleting = item }) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "삭제",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
    deleting?.let { target ->                                 // 실수로 지우지 않도록 한 번 더 확인
        ConfirmDialog(
            "문제 삭제", "이 문제를 삭제할까요?",
            { onDelete(target); deleting = null }, { deleting = null }
        )
    }
}

// ================= 문제 풀기 =================
@Composable
fun PracticeScreen(questions: List<Question>) {
    var order by remember(questions) { mutableStateOf(questions.shuffled()) }
    var index by remember(questions) { mutableIntStateOf(0) }
    var input by remember(questions) { mutableStateOf("") }
    var result by remember(questions) { mutableStateOf<Boolean?>(null) }

    if (questions.isEmpty()) {
        Column(Modifier.padding(16.dp)) {
            NoticeCard("이곳에는 아직 문제가 없어요.\n'문제 등록' 탭에서 문제를 먼저 등록해 주세요.")
            EmptyState("풀 문제가 없어요", "문제를 등록하면 섞어서 출제해 드려요", Modifier.padding(top = 32.dp))
        }
        return
    }

    val position = index % order.size                         // 이번 바퀴에서 몇 번째 문제인지 (0부터)
    val current = order[position]

    val okBg = Color(0xFFE0EBE1)                                 // 정답 카드 배경: 은은한 회녹색
    val okFg = Color(0xFF22402A)                                 // 정답 카드 글자, 아이콘색

    fun check() {                                             // 정답 확인 동작 (버튼과 키보드 완료 키가 함께 사용)
        if (result == null && input.isNotBlank()) {
            result = input.trim().equals(current.answer.trim(), ignoreCase = true)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp), // 키보드가 올라와도 스크롤 가능
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {                                              // 진행 상황
            Text(
                "${position + 1} / ${order.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(                          // 가로 진행 막대
                progress = { (position + 1f) / order.size },  // 0~1 사이 비율
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
            )
        }

        ElevatedCard(Modifier.fillMaxWidth()) {               // 문제 카드
            Column(Modifier.padding(24.dp)) {
                Text(
                    "Q",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(current.question, style = MaterialTheme.typography.titleLarge)
            }
        }

        OutlinedTextField(
            value = input, onValueChange = { input = it },
            label = { Text("내 답") }, singleLine = true,
            enabled = result == null,                         // 확인 후에는 입력 잠금
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), // 키보드 오른쪽 아래 키를 '완료'로
            keyboardActions = KeyboardActions(onDone = { check() }),       // 완료 키를 누르면 정답 확인
            modifier = Modifier.fillMaxWidth()
        )

        if (result == null) {
            Button(
                onClick = { check() },
                enabled = input.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("정답 확인") }
        } else {
            val ok = result == true
            val fg = if (ok) okFg else MaterialTheme.colorScheme.onErrorContainer
            Row(                                              // 결과 카드: 정답이면 초록, 오답이면 빨강 계열
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(if (ok) okBg else MaterialTheme.colorScheme.errorContainer)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (ok) Icons.Default.Check else Icons.Default.Close, contentDescription = null,
                    tint = fg, modifier = Modifier.padding(end = 12.dp)
                )
                Column {
                    Text(
                        if (ok) "정답이에요!" else "아쉬워요",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = fg
                    )
                    if (!ok) Text(
                        "정답: ${current.answer}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = fg
                    )
                }
            }
            Button(
                onClick = {
                    if (index + 1 >= order.size) {            // 한 바퀴를 다 풀었으면 새로 섞고 처음부터
                        order = questions.shuffled()
                        index = 0
                    } else {
                        index++
                    }
                    input = ""
                    result = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("다음 문제") }
        }
    }
}