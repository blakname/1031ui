package com.example.user_profile.data.remote

import com.example.user_profile.data.model.*
import retrofit2.http.*

interface ApiService {

    // ========================
    // 0. 인증 (Auth) - POST /google
    // ========================
    // 명세서 상 '인증'이지만, 실제 로그인 로직은 OkHttp 인터셉터(임시 토큰) 또는 별도 로그인 화면에서 처리됩니다.
    // 현재 UI 테스트를 위해 이 API 호출은 생략됩니다.

    // ========================
    // 1. 사용자 정보 (Users)
    // ========================

    // 1.1. 사용자 정보 조회 (Read) - GET /users
    @GET("users")
    suspend fun getUserProfile(): UserProfile

    // 1.2. 사용자 정보 수정 (Update) - POST /users
    // Request: User (Body로 User 객체 전체를 받음)
    @POST("users")
    suspend fun updateUserInfo(@Body profile: UserProfile): UserProfile

    // 1.3. 회원 탈퇴 (Delete) - DELETE /users
    @DELETE("users")
    suspend fun deleteUserAccount(): SuccessResponse


    // ========================
    // 2. 기프티콘 (Gifticons)
    // ========================

    // 2.1. 기프티콘 목록 조회 (Read All) - GET /gifticons
    @GET("gifticons")
    suspend fun getGifticonList(): List<Gifticon>

    // 2.2. 기프티콘 등록 (Create) - POST /gifticons
    // Request: GifticonRequest (Body)
    // *** <font color='red'>**별표 주석: GifticonRequest 데이터 모델을 명세서에 맞춰 정의했는지 확인해야 합니다.**</font> ***
    @POST("gifticons")
    suspend fun registerGifticon(@Body request: GifticonRequest): Gifticon

    // 2.3. 기프티콘 상세 조회 (Read Single) - GET /gifticons/{id}
    @GET("gifticons/{id}")
    suspend fun getGifticonDetail(@Path("id") id: Int): Gifticon

    // 2.4. 기프티콘 수정 (Update) - PUT /gifticons/{id}
    // Request: GifticonRequest (Body)
    @PUT("gifticons/{id}")
    suspend fun updateGifticon(@Path("id") id: Int, @Body request: GifticonRequest): Gifticon

    // 2.5. 기프티콘 삭제 (Delete) - DELETE /gifticons/{id}
    @DELETE("gifticons/{id}")
    suspend fun deleteGifticon(@Path("id") id: Int): SuccessResponse
}