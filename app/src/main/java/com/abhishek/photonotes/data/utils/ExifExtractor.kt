package com.abhishek.photonotes.data.utils

import android.content.Context
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import com.abhishek.photonotes.domain.model.ExifData
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ExifExtractor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Extract from a saved file path (e.g. after camera capture)
    suspend fun extractFromPath(imagePath: String): ExifData = withContext(Dispatchers.IO) {
        runCatching {
            val exif = ExifInterface(imagePath)
            buildExifData(exif)
        }.getOrDefault(ExifData())
    }

    // Extract from a content URI (e.g. gallery pick)
    suspend fun extractFromUri(uri: Uri): ExifData = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openInputStream(uri)
                ?: return@withContext ExifData()
            stream.use { ExifInterface(it) }.let { buildExifData(it) }
        }.getOrDefault(ExifData())
    }

    private fun buildExifData(exif: ExifInterface): ExifData {
        val date = exif.getAttribute(ExifInterface.TAG_DATETIME)
        val latLong = FloatArray(2)
        val hasLocation = exif.getLatLong(latLong)
        return ExifData(
            captureDate = date,
            latitude = if (hasLocation) latLong[0].toDouble() else null,
            longitude = if (hasLocation) latLong[1].toDouble() else null
        )
    }
}
