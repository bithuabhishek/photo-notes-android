package com.abhishek.photonotes.data.repository

import com.abhishek.photonotes.data.local.PhotoNoteDao
import com.abhishek.photonotes.data.mapper.toDomain
import com.abhishek.photonotes.data.mapper.toEntity
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PhotoNoteRepositoryImpl @Inject constructor(
    private val dao: PhotoNoteDao
) : PhotoNoteRepository {

    override fun getAllNotes(): Flow<List<PhotoNote>> =
        dao.getAllNotes().map { list -> list.map { it.toDomain() } }

    override fun searchNotes(query: String): Flow<List<PhotoNote>> =
        dao.searchNotes(query).map { list -> list.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): PhotoNote? =
        dao.getNoteById(id)?.toDomain()

    override suspend fun saveNote(photoNote: PhotoNote): Long =
        dao.insertNote(photoNote.toEntity())

    override suspend fun deleteNote(photoNote: PhotoNote) =
        dao.deleteNote(photoNote.toEntity())
}
