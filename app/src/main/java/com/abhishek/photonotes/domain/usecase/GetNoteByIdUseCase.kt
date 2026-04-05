package com.abhishek.photonotes.domain.usecase

import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val repository: PhotoNoteRepository
) {
    suspend operator fun invoke(id: Long): PhotoNote? = repository.getNoteById(id)
}
