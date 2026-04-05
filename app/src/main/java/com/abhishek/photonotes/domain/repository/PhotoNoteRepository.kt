package com.abhishek.photonotes.domain.repository

import com.abhishek.photonotes.domain.model.PhotoNote
import kotlinx.coroutines.flow.Flow

interface PhotoNoteRepository {
    fun getAllNotes(): Flow<List<PhotoNote>>
    fun searchNotes(query: String): Flow<List<PhotoNote>>
    suspend fun getNoteById(id: Long): PhotoNote?
    suspend fun saveNote(photoNote: PhotoNote): Long
    suspend fun deleteNote(photoNote: PhotoNote)
}
