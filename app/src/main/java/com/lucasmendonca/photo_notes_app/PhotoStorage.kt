package com.lucasmendonca.photo_notes_app

import android.graphics.Bitmap

object PhotoStorage {
    val photos = mutableListOf<Bitmap>()
    val comments = mutableListOf<String>()

    fun savePhoto(photo: Bitmap, comment: String) {
        photos.add(photo)
        comments.add(comment)
    }
}
