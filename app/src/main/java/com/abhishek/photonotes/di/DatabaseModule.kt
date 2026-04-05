package com.abhishek.photonotes.di

import android.content.Context
import androidx.room.Room
import com.abhishek.photonotes.data.local.PhotoNoteDao
import com.abhishek.photonotes.data.local.PhotoNoteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PhotoNoteDatabase =
        Room.databaseBuilder(
            context,
            PhotoNoteDatabase::class.java,
            PhotoNoteDatabase.DATABASE_NAME
        ).build()

    @Provides
    @Singleton
    fun provideDao(database: PhotoNoteDatabase): PhotoNoteDao =
        database.photoNoteDao()
}
