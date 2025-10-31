package com.example.user_profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.user_profile.data.model.*
import com.example.user_profile.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// UI 상태: 로딩, 성공, 에러를 처리하기 위한 Sealed Class
sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class ProfileViewModel(
    // *** <font color='red'>**별표 주석: 실제 ApiService 객체를 주입받거나 초기화해야 함**</font> ***
    private val apiService: ApiService
) : ViewModel() {

    // UI에서 관찰할 사용자 프로필 상태 (초기값: 로딩)
    private val _userProfileState = MutableStateFlow<UiState<UserProfile>>(UiState.Loading)
    val userProfileState: StateFlow<UiState<UserProfile>> = _userProfileState

    // UI에서 관찰할 기프티콘 목록 상태 (초기값: 로딩)
    private val _gifticonsState = MutableStateFlow<UiState<List<Gifticon>>>(UiState.Loading)
    val gifticonsState: StateFlow<UiState<List<Gifticon>>> = _gifticonsState

    // ========================
    // 1. 사용자 상호작용 함수 (UI의 버튼 클릭에 연결)
    // ========================

    // 1.1. 사용자 프로필 조회 (화면 진입 시 호출)
    fun loadUserProfile() {
        _userProfileState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val profile = apiService.getUserProfile()
                _userProfileState.value = UiState.Success(profile)
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                _userProfileState.value = UiState.Error("프로필 정보를 불러올 수 없습니다.")
            }
        }
    }

    // 1.2. 사용자 정보 수정
    // 명세서에 따라 UserProfile 객체 전체를 Body로 받습니다.
    fun updateProfile(newProfile: UserProfile) {
        viewModelScope.launch {
            try {
                // *** <font color='red'>**별표 주석: 서버 통신 후, 성공 시 _userProfileState를 업데이트해야 함**</font> ***
                val updated = apiService.updateUserInfo(newProfile)
                _userProfileState.value = UiState.Success(updated)
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                _userProfileState.value = UiState.Error("프로필 정보 수정에 실패했습니다.")
            }
        }
    }

    // 1.3. 계정 삭제 (회원 탈퇴)
    fun deleteAccount() {
        viewModelScope.launch {
            try {
                // *** <font color='red'>**별표 주석: 삭제 API 호출 후, 성공 시 로그아웃/앱 종료 등 후속 조치 필요**</font> ***
                apiService.deleteUserAccount()
                // 예: 계정 삭제 성공 처리 로직... (성공 메시지 등)
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                e.printStackTrace()
            }
        }
    }

    // 1.4. 기프티콘 목록 조회
    fun loadGifticonList() {
        _gifticonsState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val list = apiService.getGifticonList()
                _gifticonsState.value = UiState.Success(list)
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                _gifticonsState.value = UiState.Error("기프티콘 목록을 불러올 수 없습니다.")
            }
        }
    }

    // 1.5. 기프티콘 등록
    // 수정: 서버로 보낼 요청 모델인 GifticonRequest를 인자로 받도록 변경
    fun registerGifticon(request: GifticonRequest) {
        viewModelScope.launch {
            try {
                // *** <font color='red'>**별표 주석: 등록 API 호출 후, 성공 시 loadGifticonList()를 호출하여 목록 갱신 필요**</font> ***
                val newGifticon = apiService.registerGifticon(request)
                // 성공 메시지 등 처리...
                loadGifticonList() // 목록 새로고침
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                e.printStackTrace()
            }
        }
    }

    // 1.6. 기프티콘 수정
    // 수정: 기프티콘 ID와 요청 모델인 GifticonRequest를 인자로 받도록 추가
    fun updateGifticon(id: Int, request: GifticonRequest) {
        viewModelScope.launch {
            try {
                // *** <font color='red'>**별표 주석: 수정 API 호출 후, 성공 시 loadGifticonList()를 호출하여 목록 갱신 필요**</font> ***
                apiService.updateGifticon(id, request)
                loadGifticonList() // 목록 새로고침
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                e.printStackTrace()
            }
        }
    }


    // 1.7. 기프티콘 삭제
    fun deleteGifticon(id: Int) {
        viewModelScope.launch {
            try {
                // *** <font color='red'>**별표 주석: 삭제 API 호출 후, 성공 시 loadGifticonList()를 호출하여 목록 갱신 필요**</font> ***
                apiService.deleteGifticon(id)
                loadGifticonList() // 목록 새로고침
            } catch (e: Exception) {
                // *** <font color='red'>**별표 주석: 에러 발생 시 UI에 보여줄 메시지 추가 필요**</font> ***
                e.printStackTrace()
            }
        }
    }
}