package com.example.questionproject.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CalmColors = lightColorScheme(                   // 다크 색 모음은 없애고 차분한 라이트 색 하나만 사용
    primary = Color(0xFF52707C),                             // 주색: 먼지 낀 청회색 (버튼, 진행 막대, 강조)
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE7EA),                    // 주색의 연한 배경 (안내 카드, 아이콘 배경)
    onPrimaryContainer = Color(0xFF1E333B),
    secondary = Color(0xFF6C8070),                           // 보조색: 차분한 회녹색 ('전체', '소과목 없음' 카드)
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E9E2),
    onSecondaryContainer = Color(0xFF212F25),
    background = Color(0xFFF5F4F0),                          // 화면 배경: 따뜻한 오프화이트
    onBackground = Color(0xFF2B2E2F),                        // 배경 위 글자: 완전한 검정 대신 부드러운 짙은 회색
    surface = Color(0xFFF5F4F0),
    onSurface = Color(0xFF2B2E2F),
    surfaceContainerLow = Color(0xFFFDFCFA),                 // 카드 배경: 배경보다 살짝 밝아서 카드가 은은하게 떠 보인다
    surfaceContainer = Color(0xFFF9F8F5),
    surfaceContainerHigh = Color(0xFFFFFFFF),                // 팝업 창 배경
    surfaceVariant = Color(0xFFE4E6E4),
    onSurfaceVariant = Color(0xFF5E6466),                    // 보조 설명 글자색
    outline = Color(0xFF8A9193),                             // 입력창 테두리색
    outlineVariant = Color(0xFFD6D9D8),
    error = Color(0xFFA85A55),                               // 오답 계열: 톤 다운한 붉은 갈색
    onError = Color.White,
    errorContainer = Color(0xFFF2E0DE),
    onErrorContainer = Color(0xFF4A1F1C)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun QuestionProjectTheme(
    content: @Composable () -> Unit                          // darkTheme 매개변수를 없앴다: 폰 설정과 상관없이 항상 같은 모습
) {
    MaterialTheme(
        colorScheme = CalmColors,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}