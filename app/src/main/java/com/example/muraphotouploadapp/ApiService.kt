package com.example.muraphotouploadapp

import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {
    // 사진을 보낼 때 사용하는 '우체국 창구' 같은 역할입니다.
    @Multipart
    @POST("upload") // 나중에 실제 서버의 상세 주소(엔드포인트)로 바뀝니다.
    fun uploadImage(
        @Part image: MultipartBody.Part
    ): Call<Unit> // 서버 응답을 처리하는 부분 (지금은 빈 응답)
}
