package com.abhishek.photonotes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "photo_notes")
data class PhotoNoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val imagePath: String,
    val note: String,
    val captureDate: String?,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: Long
)
