package com.abhishek.photonotes.data.local

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PhotoNoteDao {

    @Query("SELECT * FROM photo_notes ORDER BY createdAt DESC")
    fun getAllNotes(): Flow<List<PhotoNoteEntity>>

    @Query("SELECT * FROM photo_notes ORDER BY createdAt DESC")
    fun getPagedDateDesc(): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes ORDER BY createdAt ASC")
    fun getPagedDateAsc(): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes ORDER BY LOWER(note) ASC")
    fun getPagedNameAsc(): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes ORDER BY LOWER(note) DESC")
    fun getPagedNameDesc(): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes WHERE note LIKE '%' || :q || '%' OR captureDate LIKE '%' || :q || '%' ORDER BY createdAt DESC")
    fun searchNotes(q: String): Flow<List<PhotoNoteEntity>>

    @Query("SELECT * FROM photo_notes WHERE note LIKE '%' || :q || '%' OR captureDate LIKE '%' || :q || '%' ORDER BY createdAt DESC")
    fun searchPagedDateDesc(q: String): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes WHERE note LIKE '%' || :q || '%' OR captureDate LIKE '%' || :q || '%' ORDER BY createdAt ASC")
    fun searchPagedDateAsc(q: String): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes WHERE note LIKE '%' || :q || '%' OR captureDate LIKE '%' || :q || '%' ORDER BY LOWER(note) ASC")
    fun searchPagedNameAsc(q: String): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes WHERE note LIKE '%' || :q || '%' OR captureDate LIKE '%' || :q || '%' ORDER BY LOWER(note) DESC")
    fun searchPagedNameDesc(q: String): PagingSource<Int, PhotoNoteEntity>

    @Query("SELECT * FROM photo_notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): PhotoNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(entity: PhotoNoteEntity): Long

    @Delete
    suspend fun deleteNote(entity: PhotoNoteEntity)
}
