package com.abhishek.photonotes.data.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject

class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun compressAndSave(
        uri: Uri,
        quality: Int = 80,
        maxWidth: Int = 1080
    ): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
            ?: error("Cannot open URI: $uri")
        val original = inputStream.use { BitmapFactory.decodeStream(it) }
            ?: error("Cannot decode bitmap from URI: $uri")
        saveCompressed(original, quality, maxWidth)
    }

    suspend fun compressAndSaveFromPath(
        filePath: String,
        quality: Int = 80,
        maxWidth: Int = 1080
    ): String = withContext(Dispatchers.IO) {
        val original = BitmapFactory.decodeFile(filePath)
            ?: error("Cannot decode bitmap from path: $filePath")
        saveCompressed(original, quality, maxWidth)
    }

    private fun saveCompressed(original: Bitmap, quality: Int, maxWidth: Int): String {
        val scaled = if (original.width > maxWidth) {
            val ratio = maxWidth.toFloat() / original.width
            Bitmap.createScaledBitmap(
                original,
                maxWidth,
                (original.height * ratio).toInt(),
                true
            )
        } else {
            original
        }

        val outputFile = File(context.filesDir, "photo_${UUID.randomUUID()}.jpg")
        FileOutputStream(outputFile).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }

        if (scaled !== original) scaled.recycle()
        original.recycle()

        return outputFile.absolutePath
    }
}
