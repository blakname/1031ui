package com.example.user_profile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =================================================================================
// 1. 데이터 모델 및 상수
// =================================================================================

// 화면 구분을 위한 Enum 클래스 정의
enum class Screen {
    HOME, SCAN, NOTIFICATION, PROFILE
}
//수정 확인
val MainWhite = Color(0xFFFFFFFF)
val MainBlack = Color(0xFF1E1E1E)
val LightGrayBackground = Color(0xFFF7F7F7)
val CardGray = Color(0xFFEEEEEE)
val RedDanger = Color(0xFFD32F2F)
val PrimaryColor = Color(0xFF007AFF)

data class StatisticItem(val label: String, val count: Int, val color: Color)
data class SettingsItem(val icon: ImageVector, val label: String, val isDanger: Boolean = false)

// =================================================================================
// 2. 메인 액티비티 (앱 실행 진입점)
// =================================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 메인 네비게이션 호스트를 시작하여 탭 전환을 관리합니다.
                    MainNavigationHost()
                }
            }
        }
    }
}


// =================================================================================
// 3. 메인 네비게이션 호스트 (화면 전환 로직)
// =================================================================================

@Composable
fun MainNavigationHost() {
    // 현재 선택된 화면 상태를 관리합니다. 기본값은 PROFILE입니다.
    val selectedScreen = remember { mutableStateOf(Screen.PROFILE) }

    Scaffold(
        // 최하단 메뉴바 구현 (선택 상태 변경 핸들러 전달)
        bottomBar = { BottomNavigationBar(selectedScreen) },
        containerColor = MainWhite
    ) { paddingValues ->
        // 선택된 상태에 따라 화면을 전환합니다.
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedScreen.value) {
                Screen.HOME -> EmptyScreen(label = "홈")
                Screen.SCAN -> EmptyScreen(label = "스캔")
                // 알림을 클릭하면 EmptyScreen.kt (빈 화면)으로 전환됩니다.
                Screen.NOTIFICATION -> EmptyScreen(label = "알림")
                Screen.PROFILE -> ProfileScreen()
            }
        }
    }
}


// =================================================================================
// 4. 컴포넌트 함수 (BottomNavigationBar, ProfileScreen 등)
// =================================================================================

// 최하단 메뉴바 구현
@Composable
fun BottomNavigationBar(selectedScreen: MutableState<Screen>) {
    val items = listOf(
        Pair(Screen.HOME, Icons.Outlined.Home),
        Pair(Screen.SCAN, Icons.Outlined.CameraAlt),
        Pair(Screen.NOTIFICATION, Icons.Outlined.Notifications),
        Pair(Screen.PROFILE, Icons.Filled.Person)
    )
    val labels = mapOf(
        Screen.HOME to "홈",
        Screen.SCAN to "스캔",
        Screen.NOTIFICATION to "알림",
        Screen.PROFILE to "프로필"
    )

    NavigationBar(
        containerColor = MainWhite,
        modifier = Modifier.height(80.dp)
    ) {
        items.forEach { (screen, icon) ->
            val isSelected = selectedScreen.value == screen
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = labels[screen],
                        modifier = Modifier.size(24.dp),
                        tint = if (isSelected) MainBlack else Color.Gray
                    )
                },
                label = {
                    Text(
                        text = labels[screen]!!,
                        fontSize = 12.sp,
                        color = if (isSelected) MainBlack else Color.Gray,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                selected = isSelected,
                onClick = { selectedScreen.value = screen } // 클릭 시 화면 상태 변경
            )
        }
    }
}

// 기존 ProfileScreen Composable (스크롤 가능한 UI)
@Composable
fun ProfileScreen() {
    val statistics = remember {
        mutableStateListOf(
            StatisticItem("보유 기프티콘", 4, MainBlack),
            StatisticItem("사용한 기프티콘", 12, Color(0xFF00C853)),
            StatisticItem("만료 방지", 2, PrimaryColor),
            StatisticItem("알림 받음", 3, PrimaryColor)
        )
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState()) // 스크롤 구현
            .fillMaxSize()
            .background(MainWhite)
            .padding(top = 16.dp, bottom = 16.dp)
    ) {
        UserProfileCard()
        Spacer(modifier = Modifier.height(20.dp))
        UsageStatisticsSection(statistics)
        Spacer(modifier = Modifier.height(30.dp))
        SettingsSection()
        Spacer(modifier = Modifier.height(30.dp))
        AppInfoSection()
        Spacer(modifier = Modifier.height(50.dp))
    }
}

// (이하 모든 보조 함수는 변경 없이 그대로 유지됩니다.)

@Composable
fun UserProfileCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MainWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(LightGrayBackground)
                    .border(1.dp, CardGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = "Profile Icon",
                    tint = Color.Gray,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.width(15.dp))
            Column {
                Text(
                    text = "사용자님",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MainBlack
                )
                Text(
                    text = "Gift Guard 사용자",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(5.dp))
                Button(
                    onClick = { /* TODO: Activation Logic */ },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFCC00)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = "활성 사용자", color = MainBlack, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun UsageStatisticsSection(statistics: List<StatisticItem>) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.BarChart, contentDescription = "통계 아이콘", tint = MainBlack, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "사용 통계",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MainBlack
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(0.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .heightIn(max = 250.dp)
                .fillMaxWidth()
        ) {
            items(statistics) { item ->
                StatisticCard(item)
            }
        }
    }
}

@Composable
fun StatisticCard(item: StatisticItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = LightGrayBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${item.count}",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = item.color
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.label,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun SettingsSection() {
    val settingsList = listOf(
        SettingsItem(Icons.Filled.CardGiftcard, "기프티콘 관리"),
        SettingsItem(Icons.Filled.Shield, "개인정보 보호"),
        SettingsItem(Icons.Filled.HelpOutline, "도움말 및 지원"),
        SettingsItem(Icons.Filled.DeleteOutline, "데이터 삭제", isDanger = true)
    )

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings Icon", tint = MainBlack, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "설정",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MainBlack
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LightGrayBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column {
                settingsList.forEachIndexed { index, item ->
                    SettingsRow(item)
                    if (index < settingsList.lastIndex) {
                        Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.padding(start = 20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsRow(item: SettingsItem) {
    val textColor = if (item.isDanger) RedDanger else MainBlack
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO: Click Event */ }
            .padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                item.icon,
                contentDescription = item.label,
                tint = textColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(15.dp))
            Text(
                text = item.label,
                fontSize = 16.sp,
                color = textColor
            )
        }
        if (!item.isDanger) {
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "이동",
                tint = Color.Gray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun AppInfoSection() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = "앱 정보",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = MainBlack
        )

        Spacer(modifier = Modifier.height(15.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = LightGrayBackground),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                AppInfoRow("버전", "1.0.0")
                Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
                AppInfoRow("개발팀", "5ighting Team")
                Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
                AppInfoRow("프로젝트", "캡스톤디자인 II")

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Gift Guard - 위치 기반 기프티콘 만료 알림 앱",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Text(
                    text = "© 2024 5ighting Team. All rights reserved.",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
fun AppInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 16.sp, color = MainBlack)
        Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MainBlack)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    MaterialTheme {
        MainNavigationHost()
    }
}
