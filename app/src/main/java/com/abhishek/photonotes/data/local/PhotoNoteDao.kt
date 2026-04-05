package com.abhishek.photonotes.data.local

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

    @Query(
        """
        SELECT * FROM photo_notes
        WHERE note LIKE '%' || :query || '%'
           OR captureDate LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
        """
    )
    fun searchNotes(query: String): Flow<List<PhotoNoteEntity>>

    @Query("SELECT * FROM photo_notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: Long): PhotoNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(entity: PhotoNoteEntity): Long

    @Delete
    suspend fun deleteNote(entity: PhotoNoteEntity)
}
