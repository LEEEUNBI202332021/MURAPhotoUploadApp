package com.example.muraphotouploadapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    // 사진첩 도구 선언: 사진을 선택하면 Uri를 반환받음
    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val ivPreview = findViewById<ImageView>(R.id.iv_preview)
            ivPreview.setImageURI(it)
            ivPreview.visibility = android.view.View.VISIBLE
            findViewById<android.view.View>(R.id.ll_upload_placeholder).visibility = android.view.View.GONE
            uploadImage(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 버튼 클릭 시 갤러리 실행 (이미지 타입만 필터링)
        findViewById<android.view.View>(R.id.btn_gallery).setOnClickListener {
            getContent.launch("image/*")
        }
    }

    /**
     * 선택한 이미지를 서버로 전송하는 함수
     */
    private fun uploadImage(uri: Uri) {
        try {
            // 1. Uri를 통해 이미지 데이터를 바이트 배열로 읽기
            val inputStream = contentResolver.openInputStream(uri)
            val fileBytes = inputStream?.use { it.readBytes() }
            
            if (fileBytes == null) {
                Toast.makeText(this, "이미지를 읽을 수 없습니다.", Toast.LENGTH_SHORT).show()
                return
            }

            // 2. 서버 전송을 위한 MultipartBody 구성
            val requestFile = RequestBody.create(MediaType.parse("image/*"), fileBytes)
            val body = MultipartBody.Part.createFormData("image", "upload.jpg", requestFile)

            // 3. Retrofit을 이용해 서버 전송 요청
            val call = RetrofitClient.instance.uploadImage(body)
            call.enqueue(object : Callback<Unit> {
                override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@MainActivity, "전송 성공!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "서버 오류: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                    // 결과 화면으로 이동 (테스트를 위해 성공/실패 상관없이 이동)
                    moveToResultActivity(uri)
                }

                override fun onFailure(call: Call<Unit>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "네트워크 오류: ${t.message}", Toast.LENGTH_SHORT).show()
                    // 테스트를 위해 실패 시에도 결과 화면으로 이동
                    moveToResultActivity(uri)
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "오류 발생: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 결과 화면(ResultActivity)으로 이동하는 함수
     * @param uri 선택한 이미지의 Uri
     */
    private fun moveToResultActivity(uri: Uri) {
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("photo_uri", uri.toString())
        }
        startActivity(intent)
    }
}
