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
    val subject by vm.subject.collectAsState()              // Flow를 Compose State로 변환, 값이 바뀌면 화면이 갱신
    val questions by vm.questions.collectAsState()

    Column {                                                // 위에서 아래로 쌓는다
        Row(Modifier.padding(8.dp)) {                       // 과목 선택 칩을 가로로 배치
            vm.subjects.forEach { name ->                   // 과목마다 칩 하나씩
                FilterChip(
                    selected = name == subject,             // 현재 과목이면 강조
                    onClick = { vm.selectSubject(name) },   // 누르면 과목 변경
                    label = { Text(name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        TabRow(selectedTabIndex = tab) {                    // 탭 줄
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("문제 등록") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("문제 풀기") })
        }
        if (tab == 0) RegisterScreen(questions, vm::add, vm::delete) // 탭에 따라 화면 전환, vm::add는 함수 자체를 넘기는 문법
        else PracticeScreen(questions)
    }
}

@Composable
fun RegisterScreen(
    questions: List<Question>,
    onAdd: (String, String) -> Unit,                        // 문제와 답을 받아 저장하는 함수
    onDelete: (Question) -> Unit
) {
    var q by remember { mutableStateOf("") }                // 문제 입력칸의 현재 글자
    var a by remember { mutableStateOf("") }                // 답 입력칸의 현재 글자

    Column(Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = q, onValueChange = { q = it },          // 글자를 칠 때마다 상태 갱신
            label = { Text("문제") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = a, onValueChange = { a = it },
            label = { Text("답") }, modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = { onAdd(q.trim(), a.trim()); q = ""; a = "" }, // 앞뒤 공백 제거 후 저장하고 입력칸 비우기
            enabled = q.isNotBlank() && a.isNotBlank()      // 둘 다 채워졌을 때만 버튼 활성화
        ) { Text("추가") }

        LazyColumn {                                        // 긴 목록은 화면에 보이는 것만 그린다
            items(questions, key = { it.id }) { item ->     // key로 항목을 구분해야 삭제 시 깜빡임이 줄어든다
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item.question, Modifier.weight(1f)) // 남는 가로 공간을 차지
                    TextButton(onClick = { onDelete(item) }) { Text("삭제") }
                }
            }
        }
    }
}

@Composable
fun PracticeScreen(questions: List<Question>) {
    var index by remember { mutableIntStateOf(0) }          // 지금 몇 번째 문제인지
    var input by remember { mutableStateOf("") }            // 내가 입력한 답
    var result by remember { mutableStateOf<Boolean?>(null) } // null 확인 전, true 정답, false 오답

    if (questions.isEmpty()) {                              // 문제가 없으면 안내만 보여준다
        Text("등록된 문제가 없어요", Modifier.padding(16.dp))
        return                                              // 아래 코드는 실행하지 않는다
    }

    val current = questions[index % questions.size]         // 나머지 연산: 끝까지 가면 처음으로 돌아가 반복, 목록 길이가 줄어도 안전

    Column(Modifier.padding(16.dp)) {
        Text(current.question, style = MaterialTheme.typography.titleMedium) // 문제 표시
        OutlinedTextField(
            value = input, onValueChange = { input = it },
            label = { Text("답 입력") }, modifier = Modifier.fillMaxWidth(),
            enabled = result == null                        // 확인 후에는 입력 잠금
        )
        if (result == null) {                               // 아직 확인 전이면 "정답 확인" 버튼
            Button(onClick = {
                result = input.trim().equals(current.answer.trim(), ignoreCase = true) // 공백 제거, 대소문자 무시하고 비교
            }) { Text("정답 확인") }
        } else {                                            // 확인 후에는 결과와 "다음" 버튼
            Text(if (result == true) "정답!" else "오답! 정답: ${current.answer}") // 틀리면 정답을 보여준다
            Button(onClick = {
                index++                                     // 다음 문제로
                input = ""                                  // 입력칸 비우기
                result = null                               // 확인 전 상태로 되돌리기
            }) { Text("다음 문제") }
        }
    }
}