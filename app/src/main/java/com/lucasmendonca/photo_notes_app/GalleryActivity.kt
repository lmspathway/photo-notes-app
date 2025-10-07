package com.lucasmendonca.photo_notes_app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GalleryActivity : AppCompatActivity() {

    private lateinit var linearLayoutGallery: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gallery)

        linearLayoutGallery = findViewById(R.id.linearLayoutGallery)
        val btnBack: Button = findViewById(R.id.btnBack)
        val btnNewPhoto: Button = findViewById(R.id.btnNewPhoto)

        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        btnNewPhoto.setOnClickListener {
            val intent = Intent(this, TakePhotoActivity::class.java)
            startActivity(intent)
            finish()
        }

        displayPhotos()
    }

    private fun displayPhotos() {
        linearLayoutGallery.removeAllViews()
        for (i in PhotoStorage.photos.indices) {
            val photo = PhotoStorage.photos[i]
            val comment = PhotoStorage.comments[i]

            // ImageView
            val imageView = ImageView(this)
            imageView.setImageBitmap(photo)
            imageView.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                600
            )
            imageView.setPadding(0, 0, 0, 8)
            linearLayoutGallery.addView(imageView)

            val textView = TextView(this)
            textView.text = comment
            textView.setPadding(0,0,0,8)
            linearLayoutGallery.addView(textView)

            val buttonEdit = Button(this)
            buttonEdit.text = "Edit Comment"
            buttonEdit.setOnClickListener {
                showEditDialog(i)
            }
            linearLayoutGallery.addView(buttonEdit)
        }
    }

    private fun showEditDialog(index: Int) {
        val editText = EditText(this)
        editText.setText(PhotoStorage.comments[index])

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit Comment")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                PhotoStorage.comments[index] = editText.text.toString()
                displayPhotos()
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }
}
