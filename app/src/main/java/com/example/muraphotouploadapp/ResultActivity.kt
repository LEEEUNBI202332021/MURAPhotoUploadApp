package com.example.muraphotouploadapp

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.OutputStream

class ResultActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_result)
        
        // Window Insets for edge-to-edge
        val rootLayout = findViewById<View>(R.id.cl_result_content)
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Display passed image
        val uriString = intent.getStringExtra("photo_uri")
        if (uriString != null) {
            val photoUri = Uri.parse(uriString)
            findViewById<ImageView>(R.id.iv_result_photo).setImageURI(photoUri)
        }

        // 2. Save Report Button
        findViewById<View>(R.id.btn_save_result).setOnClickListener {
            saveLayoutAsImage(rootLayout)
        }
    }

    /**
     * Captures the specified view as a bitmap and saves it to the gallery.
     * Uses Canvas to draw the view and MediaStore for compatibility across Android versions.
     */
    private fun saveLayoutAsImage(view: View) {
        // Create bitmap from view
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        val filename = "MURA_Analysis_${System.currentTimeMillis()}.png"
        var fos: OutputStream? = null

        // Support for Android 10 (Q) and above using MediaStore
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentResolver?.also { resolver ->
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MURA")
                }
                val imageUri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                fos = imageUri?.let { resolver.openOutputStream(it) }
            }
        } else {
            // Support for older versions
            val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
            val image = java.io.File(imagesDir, filename)
            fos = java.io.FileOutputStream(image)
        }

        fos?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            Toast.makeText(this, "리포트가 갤러리에 저장되었습니다.", Toast.LENGTH_SHORT).show()
        } ?: run {
            Toast.makeText(this, "리포트 저장에 실패했습니다.", Toast.LENGTH_SHORT).show()
        }
    }
}
