package com.abhishek.photonotes.domain.usecase

import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllNotesUseCase @Inject constructor(
    private val repository: PhotoNoteRepository
) {
    operator fun invoke(): Flow<List<PhotoNote>> = repository.getAllNotes()
}
