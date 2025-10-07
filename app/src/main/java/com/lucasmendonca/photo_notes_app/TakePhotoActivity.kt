package com.lucasmendonca.photo_notes_app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class TakePhotoActivity : AppCompatActivity() {

    private var currentPhoto: Bitmap? = null
    private lateinit var takePictureLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_take_photo)

        val imageViewPhoto: ImageView = findViewById(R.id.imageViewPhoto)
        val editTextComment: EditText = findViewById(R.id.editTextComment)
        val btnRetakePhoto: Button = findViewById(R.id.btnRetakePhoto)
        val btnSavePhoto: Button = findViewById(R.id.btnSavePhoto)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        }

        takePictureLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val imageBitmap: Bitmap? = if (android.os.Build.VERSION.SDK_INT >= 33) {
                    result.data?.extras?.getParcelable("data", Bitmap::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    result.data?.extras?.getParcelable<Bitmap>("data")
                }
                if (imageBitmap != null) {
                    currentPhoto = imageBitmap
                    imageViewPhoto.setImageBitmap(imageBitmap)
                } else {
                    Toast.makeText(this, "Failed to take a photo", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnRetakePhoto.setOnClickListener {
            openCamera()
        }

        btnSavePhoto.setOnClickListener {
            val comment = editTextComment.text.toString()
            if (currentPhoto != null) {
                PhotoStorage.savePhoto(currentPhoto!!, comment)
                val intent = Intent(this, GalleryActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Take a photo before saving!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(packageManager) != null) {
            takePictureLauncher.launch(takePictureIntent)
        } else {
            Toast.makeText(this, "Cannot open camera", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Camera permission necessary", Toast.LENGTH_LONG).show()
        }
    }
}
