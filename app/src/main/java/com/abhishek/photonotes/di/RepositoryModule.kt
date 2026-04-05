package com.abhishek.photonotes.di

import com.abhishek.photonotes.data.repository.PhotoNoteRepositoryImpl
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPhotoNoteRepository(
        impl: PhotoNoteRepositoryImpl
    ): PhotoNoteRepository
}
