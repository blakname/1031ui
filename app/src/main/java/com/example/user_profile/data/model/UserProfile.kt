package com.example.user_profile.data.model

import com.google.gson.annotations.SerializedName

// ===============================================
// 2. 사용자 프로필 데이터 모델
// ===============================================
data class UserProfile(
    // *** <font color='red'>**별표 주석: 실제 서버 응답 필드 이름에 맞춰 정확하게 수정 필요**</font> ***
    @SerializedName("user_id") val userId: String,
    @SerializedName("nickname") val nickname: String,
    @SerializedName("status") val status: String
)

// ===============================================
// 3. 일반적인 응답 모델 (삭제 등)
// ===============================================
data class SuccessResponse(
    @SerializedName("message") val message: String,
    @SerializedName("success") val success: Boolean
)