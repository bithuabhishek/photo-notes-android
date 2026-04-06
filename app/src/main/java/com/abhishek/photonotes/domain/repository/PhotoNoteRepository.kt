package com.abhishek.photonotes.domain.repository

import androidx.paging.PagingData
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import kotlinx.coroutines.flow.Flow

interface PhotoNoteRepository {
    fun getAllNotes(): Flow<List<PhotoNote>>
    fun getPagedNotes(sortOrder: SortOrder): Flow<PagingData<PhotoNote>>
    fun searchNotes(query: String): Flow<List<PhotoNote>>
    fun searchNotesPaged(query: String, sortOrder: SortOrder): Flow<PagingData<PhotoNote>>
    suspend fun getNoteById(id: Long): PhotoNote?
    suspend fun saveNote(photoNote: PhotoNote): Long
    suspend fun deleteNote(photoNote: PhotoNote)
}
