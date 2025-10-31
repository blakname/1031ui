package com.example.user_profile.data.model

import com.google.gson.annotations.SerializedName

// ===============================================
// 1. 기프티콘 데이터 모델 (서버로부터 받는 응답 데이터)
// ===============================================
data class Gifticon(
    // *** <font color='red'>**별표 주석: 실제 서버 응답 필드 이름에 맞춰 정확하게 수정 필요**</font> ***
    // (현재는 일반적인 기프티콘 정보 필드를 포함하여 정의했습니다.)

    // 기프티콘 고유 ID (Int)
    @SerializedName("id") val id: Int,

    // 기프티콘 상품 이름 (String)
    @SerializedName("product_name") val productName: String,

    // 바코드 이미지 URL (String)
    @SerializedName("image_url") val imageUrl: String,

    // 유효기간 (String 또는 Long. 서버 형식에 따라 변경 필요)
    @SerializedName("expiry_date") val expiryDate: String,

    // 사용 여부 (Boolean)
    @SerializedName("is_used") val isUsed: Boolean,

    // 만료 임박 알림 설정 여부 (Boolean)
    @SerializedName("is_notified") val isNotified: Boolean
)


// ===============================================
// 2. 기프티콘 등록/수정 요청에 사용되는 데이터 모델
// ===============================================
// POST /gifticons 또는 PUT /gifticons/{id} 요청 시 서버로 보낼 데이터를 정의합니다.
// 이 클래스의 필드는 서버가 등록/수정 시 요구하는 필드와 일치해야 합니다.
data class GifticonRequest(
    // *** <font color='red'>**별표 주석: 명세서에 따라 등록/수정 시 서버로 보낼 필드를 정확히 채워 넣어야 합니다.**</font> ***
    @SerializedName("product_name") val productName: String,
    @SerializedName("image_base64") val imageBase64: String, // 이미지 파일을 Base64로 인코딩하여 보낸다고 가정
    @SerializedName("expiry_date") val expiryDate: String
)