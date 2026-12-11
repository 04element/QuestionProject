package com.example.questionproject.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.questionproject.R                           // res 폴더의 자원(R.font...)을 쓰기 위한 import

val Pretendard = FontFamily(                                   // 글꼴 하나에 굵기별 파일을 묶은 "글꼴 가족"
    Font(R.font.pretendard_regular, FontWeight.Normal),        // 보통 굵기
    Font(R.font.pretendard_medium, FontWeight.Medium),         // 약간 굵게
    Font(R.font.pretendard_semibold, FontWeight.SemiBold),     // 더 굵게 (제목에 사용)
    Font(R.font.pretendard_bold, FontWeight.Bold)              // 가장 굵게
)

private val Base =
    Typography()                                // Material3 기본 글자 크기 설정을 가져온다 (크기, 줄 간격은 그대로 쓴다)

val Typography = Typography(                                   // 기본 설정에서 글꼴만 Pretendard로 바꾼 새 설정
    displayLarge = Base.displayLarge.copy(fontFamily = Pretendard),
    displayMedium = Base.displayMedium.copy(fontFamily = Pretendard),
    displaySmall = Base.displaySmall.copy(fontFamily = Pretendard),
    headlineLarge = Base.headlineLarge.copy(fontFamily = Pretendard),
    headlineMedium = Base.headlineMedium.copy(fontFamily = Pretendard),
    headlineSmall = Base.headlineSmall.copy(fontFamily = Pretendard),
    titleLarge = Base.titleLarge.copy(fontFamily = Pretendard),
    titleMedium = Base.titleMedium.copy(fontFamily = Pretendard),
    titleSmall = Base.titleSmall.copy(fontFamily = Pretendard),
    bodyLarge = Base.bodyLarge.copy(fontFamily = Pretendard),
    bodyMedium = Base.bodyMedium.copy(fontFamily = Pretendard),
    bodySmall = Base.bodySmall.copy(fontFamily = Pretendard),
    labelLarge = Base.labelLarge.copy(fontFamily = Pretendard),
    labelMedium = Base.labelMedium.copy(fontFamily = Pretendard),
    labelSmall = Base.labelSmall.copy(fontFamily = Pretendard)
)