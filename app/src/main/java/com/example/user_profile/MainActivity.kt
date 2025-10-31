package com.example.user_profile

import android.os.Bundle
import android.util.Log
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.user_profile.data.model.* // 데이터 모델 import
import com.example.user_profile.data.remote.ApiService // API 서비스 import
import com.example.user_profile.presentation.viewmodel.ProfileViewModel // ViewModel import
import com.example.user_profile.presentation.viewmodel.UiState // UiState import


import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
// =================================================================================
// 1. 데이터 모델 및 상수
// =================================================================================

// 화면 구분을 위한 Enum 클래스 정의
enum class Screen {
    HOME, SCAN, NOTIFICATION, PROFILE
}

val MainWhite = Color(0xFFFFFFFF)
val MainBlack = Color(0xFF1E1E1E)
val LightGrayBackground = Color(0xFFF7F7F7)
val CardGray = Color(0xFFEEEEEE)
val RedDanger = Color(0xFFD32F2F)
val PrimaryColor = Color(0xFF007AFF)

data class StatisticItem(val label: String, val count: Int, val color: Color)
data class SettingsItem(val icon: ImageVector, val label: String, val isDanger: Boolean = false)

// =================================================================================
// 2. 메인 액티비티 (앱 실행 진입점) 및 Retrofit 초기화
// =================================================================================

// *** <font color='red'>**별표 주석: Retrofit 인스턴스를 초기화하는 싱글톤 객체 (DI 라이브러리 미사용 시)**</font> ***
// MainActivity.kt 파일 내 RetrofitClient 수정
object RetrofitClient {
    // 1. 임시 토큰을 여기에 하드코딩합니다. 'YOUR_BACKEND_TEST_TOKEN_STRING' 부분을 백엔드 팀이 준 실제 토큰으로 교체하세요.
    // 명세서에 Authorization: (JWT)로 되어있으므로, 토큰 앞에 'Bearer '를 붙여야 합니다.
    const val TEMP_AUTH_TOKEN = "Bearer YOUR_BACKEND_TEST_TOKEN_STRING"

    // 2. 새로운 이미지에서 확인된 실제 백엔드 URL로 변경되었습니다.
    private const val BASE_URL = "https://unijugate-unaccessible-korean.ngrok-free.dev/"

    // OkHttpClient를 설정하여 모든 요청에 토큰을 자동으로 추가합니다.
    private val okHttpClient = OkHttpClient.Builder()
        // OkHttp 인터셉터를 사용하여 모든 API 요청에 Authorization 헤더를 추가합니다.
        .addInterceptor { chain ->
            val original = chain.request()
            // 3. Authorization 헤더에 임시 토큰을 추가합니다.
            val requestBuilder = original.newBuilder()
                .header("Authorization", TEMP_AUTH_TOKEN)
                .method(original.method, original.body)

            chain.proceed(requestBuilder.build())
        }
        // *** <font color='red'>**별표 주석: 디버깅을 위해 logging-interceptor를 추가할 수 있습니다.**</font> ***
        .build()

    // apiService 생성 시 okHttpClient를 사용하도록 수정
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient) // OkHttpClient를 Retrofit에 연결
            .build()
            .create(ApiService::class.java)
    }
}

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

// ViewModel을 수동으로 생성하기 위한 Factory (DI 라이브러리 미사용 시 필요)
class ProfileViewModelFactory(private val apiService: ApiService) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(apiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// =================================================================================
// 3. 메인 네비게이션 호스트 (화면 전환 로직)
// =================================================================================

@Composable
fun MainNavigationHost() {
    val selectedScreen = remember { mutableStateOf(Screen.PROFILE) }

    // ViewModel을 Factory를 사용하여 생성합니다.
    val profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(RetrofitClient.apiService)
    )

    Scaffold(
        bottomBar = { BottomNavigationBar(selectedScreen) },
        containerColor = MainWhite
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (selectedScreen.value) {
                Screen.HOME -> EmptyScreen(label = "홈")
                Screen.SCAN -> EmptyScreen(label = "스캔")
                Screen.NOTIFICATION -> EmptyScreen(label = "알림")
                // 수정: ProfileScreen에 ViewModel을 전달합니다.
                Screen.PROFILE -> ProfileScreen(profileViewModel)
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

@Composable
fun EmptyScreen(label: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "$label 화면 (준비 중)", fontSize = 24.sp, color = Color.Gray)
    }
}

// 기존 ProfileScreen Composable (스크롤 가능한 UI)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    // ViewModel 상태를 관찰합니다.
    val userProfileState by viewModel.userProfileState.collectAsState()
    val gifticonsState by viewModel.gifticonsState.collectAsState()

    // 화면 진입 시 프로필과 기프티콘 목록을 로드합니다.
    LaunchedEffect(Unit) {
        viewModel.loadUserProfile()
        viewModel.loadGifticonList()
    }

    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
            .background(MainWhite)
            .padding(top = 16.dp, bottom = 16.dp)
    ) {
        // 1. 사용자 프로필 카드
        when (userProfileState) {
            is UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            is UiState.Error -> Text("프로필 로드 에러: ${(userProfileState as UiState.Error).message}", color = RedDanger, modifier = Modifier.padding(16.dp))
            is UiState.Success -> UserProfileCard((userProfileState as UiState.Success<UserProfile>).data)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 2. 사용 통계 섹션
        when (gifticonsState) {
            is UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
            is UiState.Error -> Text("통계 로드 에러: ${(gifticonsState as UiState.Error).message}", color = RedDanger, modifier = Modifier.padding(16.dp))
            is UiState.Success -> {
                // 통계 계산: 실제 API 데이터를 기반으로 통계 항목을 만듭니다.
                val gifticonList = (gifticonsState as UiState.Success<List<Gifticon>>).data
                val statistics = remember(gifticonList) {
                    mutableStateListOf(
                        StatisticItem("보유 기프티콘", gifticonList.size, MainBlack),
                        StatisticItem("사용한 기프티콘", gifticonList.count { it.isUsed }, Color(0xFF00C853)),
                        StatisticItem("만료 임박", 0, PrimaryColor), // *** <font color='red'>**별표 주석: 만료 임박 로직 추가 필요**</font> ***
                        StatisticItem("알림 받음", 0, PrimaryColor) // *** <font color='red'>**별표 주석: 알림 통계 로직 추가 필요**</font> ***
                    )
                }
                UsageStatisticsSection(statistics)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        // 3. 설정 섹션 (ViewModel 연결)
        SettingsSection(viewModel)
        Spacer(modifier = Modifier.height(30.dp))
        // 4. 앱 정보 섹션
        AppInfoSection()
        Spacer(modifier = Modifier.height(50.dp))
    }
}

// UserProfileCard의 인자를 실제 데이터 모델로 변경
@Composable
fun UserProfileCard(profile: UserProfile) {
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
                    text = profile.nickname, // ViewModel에서 가져온 데이터로 변경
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
                    // *** <font color='red'>**별표 주석: 실제 '활성 사용자' 버튼 클릭 시의 로직(예: 상태 변경 API) 호출로 변경 필요**</font> ***
                    onClick = { Log.d("UI", "활성 사용자 버튼 클릭") },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFCC00)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = profile.status, color = MainBlack, fontSize = 12.sp) // ViewModel 데이터 사용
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

// SettingsSection에 ViewModel을 전달합니다.
@Composable
fun SettingsSection(viewModel: ProfileViewModel) {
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
                    // 클릭 이벤트에 ViewModel 함수를 연결합니다.
                    SettingsRow(item) {
                        when(item.label) {
                            "기프티콘 관리" -> viewModel.loadGifticonList() // 기프티콘 목록 조회 함수 연결
                            "개인정보 보호" -> Log.d("UI", "개인정보 보호 클릭")
                            "도움말 및 지원" -> Log.d("UI", "도움말 및 지원 클릭")
                            "데이터 삭제" -> {
                                // *** <font color='red'>**별표 주석: 실제 계정 삭제 시, 확인 대화상자(Alert Dialog)를 띄운 후 deleteAccount() 호출**</font> ***
                                viewModel.deleteAccount()
                            }
                        }
                    }
                    if (index < settingsList.lastIndex) {
                        Divider(color = Color.LightGray.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.padding(start = 20.dp))
                    }
                }
            }
        }
    }
}

// SettingsRow의 시그니처를 수정하여 클릭 이벤트를 콜백으로 받습니다.
@Composable
fun SettingsRow(item: SettingsItem, onClick: () -> Unit) {
    val textColor = if (item.isDanger) RedDanger else MainBlack
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() } // <--- ViewModel 함수 또는 이동 로직 호출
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