package com.abhishek.photonotes.domain.usecase

import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import javax.inject.Inject

class SaveNoteUseCase @Inject constructor(
    private val repository: PhotoNoteRepository
) {
    suspend operator fun invoke(photoNote: PhotoNote): Long =
        repository.saveNote(photoNote)
}
