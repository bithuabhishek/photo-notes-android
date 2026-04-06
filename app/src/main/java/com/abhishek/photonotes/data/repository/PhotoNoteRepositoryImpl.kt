package com.abhishek.photonotes.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.abhishek.photonotes.data.local.PhotoNoteDao
import com.abhishek.photonotes.data.mapper.toDomain
import com.abhishek.photonotes.data.mapper.toEntity
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private const val PAGE_SIZE = 20

class PhotoNoteRepositoryImpl @Inject constructor(
    private val dao: PhotoNoteDao
) : PhotoNoteRepository {

    override fun getAllNotes(): Flow<List<PhotoNote>> =
        dao.getAllNotes().map { it.map { e -> e.toDomain() } }

    override fun getPagedNotes(sortOrder: SortOrder): Flow<PagingData<PhotoNote>> =
        Pager(pagingConfig()) {
            when (sortOrder) {
                SortOrder.DATE_DESC -> dao.getPagedDateDesc()
                SortOrder.DATE_ASC  -> dao.getPagedDateAsc()
                SortOrder.NAME_ASC  -> dao.getPagedNameAsc()
                SortOrder.NAME_DESC -> dao.getPagedNameDesc()
            }
        }.flow.map { it.map { e -> e.toDomain() } }

    override fun searchNotes(query: String): Flow<List<PhotoNote>> =
        dao.searchNotes(query).map { it.map { e -> e.toDomain() } }

    override fun searchNotesPaged(query: String, sortOrder: SortOrder): Flow<PagingData<PhotoNote>> =
        Pager(pagingConfig()) {
            when (sortOrder) {
                SortOrder.DATE_DESC -> dao.searchPagedDateDesc(query)
                SortOrder.DATE_ASC  -> dao.searchPagedDateAsc(query)
                SortOrder.NAME_ASC  -> dao.searchPagedNameAsc(query)
                SortOrder.NAME_DESC -> dao.searchPagedNameDesc(query)
            }
        }.flow.map { it.map { e -> e.toDomain() } }

    override suspend fun getNoteById(id: Long): PhotoNote? =
        dao.getNoteById(id)?.toDomain()

    override suspend fun saveNote(photoNote: PhotoNote): Long =
        dao.insertNote(photoNote.toEntity())

    override suspend fun deleteNote(photoNote: PhotoNote) =
        dao.deleteNote(photoNote.toEntity())

    private fun pagingConfig() = PagingConfig(
        pageSize = PAGE_SIZE,
        prefetchDistance = PAGE_SIZE / 2,
        enablePlaceholders = false
    )
}
