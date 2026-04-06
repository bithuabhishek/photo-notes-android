package com.abhishek.photonotes.domain.usecase

import androidx.paging.PagingData
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import com.abhishek.photonotes.domain.repository.PhotoNoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchNotesPagedUseCase @Inject constructor(
    private val repository: PhotoNoteRepository
) {
    operator fun invoke(query: String, sortOrder: SortOrder): Flow<PagingData<PhotoNote>> =
        repository.searchNotesPaged(query, sortOrder)
}
