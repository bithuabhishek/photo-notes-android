package com.abhishek.photonotes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [PhotoNoteEntity::class],
    version = 1,
    exportSchema = true
)
abstract class PhotoNoteDatabase : RoomDatabase() {

    abstract fun photoNoteDao(): PhotoNoteDao

    companion object {
        const val DATABASE_NAME = "photo_notes_db"
    }
}
