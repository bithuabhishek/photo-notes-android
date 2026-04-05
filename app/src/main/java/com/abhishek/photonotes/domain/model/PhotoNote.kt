package com.abhishek.photonotes.domain.model

data class PhotoNote(
    val id: Long = 0L,
    val imagePath: String,
    val note: String = "",
    val captureDate: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis()
)
