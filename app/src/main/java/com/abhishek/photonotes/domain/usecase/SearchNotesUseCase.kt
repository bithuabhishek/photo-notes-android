package com.abhishek.photonotes.domain.usecase

import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchNotesUseCase @Inject constructor(
    private val repository: PhotoNoteRepository
) {
    operator fun invoke(query: String): Flow<List<PhotoNote>> =
        repository.searchNotes(query)
}
