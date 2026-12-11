package com.example.questionproject

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*                   // Box, Column, Row, Spacer, padding, size 등을 한 번에
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*                           // Text, Icon, IconButton, ElevatedCard 등을 한 번에
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ScreenHeader(                                             // 화면 맨 위의 제목 영역
    title: String,
    subtitle: String? = null,                                 // 작은 설명 (없어도 됨)
    onBack: (() -> Unit)? = null                              // 뒤로가기 동작 (없으면 화살표를 안 보여준다)
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (onBack == null) 20.dp else 8.dp, // 화살표가 있으면 왼쪽 여백을 줄여 정렬을 맞춘다
                vertical = 12.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로") // 뒤로가기 화살표
            }
        }
        Column {
            Text(
                title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant // 은은한 회색빛 글자
                )
            }
        }
    }
}

@Composable
fun NoticeCard(text: String, modifier: Modifier = Modifier) { // 눈에 띄는 안내 카드
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)                 // 모서리를 둥글게 자른다
            .background(MaterialTheme.colorScheme.primaryContainer) // 연한 인디고 배경
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            Icons.Default.Info, contentDescription = null,    // 안내(i) 아이콘, 장식이라 설명은 null
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(end = 12.dp)
                .size(24.dp)
        )
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier
) { // 비어 있을 때 보여주는 가운데 정렬 안내
    Column(
        modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally    // 가운데 정렬
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) { Text("📚", fontSize = 32.sp) }                    // 동그란 배경 안의 이모지
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ItemCard(                                                 // 대과목, 소과목 목록의 한 줄
    title: String,
    leading: String,                                          // 왼쪽 동그라미 안에 넣을 글자나 이모지
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tonal: Boolean = false,                                   // true면 청록색 카드 ('전체', '소과목 없음'용)
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    ElevatedCard(                                             // 살짝 떠 있는 느낌의 카드
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (tonal) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)                 // 줄 전체가 눌린다
                .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(                                              // 왼쪽 동그라미
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (tonal) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    leading,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (tonal) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {                     // 남는 가로 공간을 제목이 차지
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (subtitle != null) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (onEdit != null) IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "수정",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onDelete != null) IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "삭제",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (onEdit == null && onDelete == null) {         // 수정, 삭제가 없는 줄에는 "다음으로 간다"는 화살표
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
    }
}