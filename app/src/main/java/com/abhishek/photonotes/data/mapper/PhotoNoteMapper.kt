package com.abhishek.photonotes.data.mapper

import com.abhishek.photonotes.data.local.PhotoNoteEntity
import com.abhishek.photonotes.domain.model.PhotoNote

fun PhotoNoteEntity.toDomain(): PhotoNote = PhotoNote(
    id = id,
    imagePath = imagePath,
    note = note,
    captureDate = captureDate,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt
)

fun PhotoNote.toEntity(): PhotoNoteEntity = PhotoNoteEntity(
    id = id,
    imagePath = imagePath,
    note = note,
    captureDate = captureDate,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt
)
