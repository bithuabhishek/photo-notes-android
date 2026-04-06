package com.abhishek.photonotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import com.abhishek.photonotes.domain.usecase.DeleteNoteUseCase
import com.abhishek.photonotes.domain.usecase.GetPagedNotesUseCase
import com.abhishek.photonotes.domain.usecase.SearchNotesPagedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteListUiState(
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val error: String? = null
)

private data class SearchParams(val query: String, val sortOrder: SortOrder)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val getPagedNotesUseCase: GetPagedNotesUseCase,
    private val searchNotesPagedUseCase: SearchNotesPagedUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DATE_DESC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NoteListUiState> = combine(
        _searchQuery, _sortOrder, _errorMessage
    ) { query, sort, error ->
        NoteListUiState(searchQuery = query, sortOrder = sort, error = error)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState()
    )

    val pagedNotes: StateFlow<PagingData<PhotoNote>> = combine(
        _searchQuery.debounce(300L),
        _sortOrder
    ) { query, sort -> SearchParams(query, sort) }
        .flatMapLatest { (query, sort) ->
            if (query.isBlank()) getPagedNotesUseCase(sort)
            else searchNotesPagedUseCase(query, sort)
        }
        .cachedIn(viewModelScope)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PagingData.empty()
        )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSortOrderChange(sortOrder: SortOrder) {
        _sortOrder.value = sortOrder
    }

    fun deleteNote(photoNote: PhotoNote) {
        viewModelScope.launch {
            runCatching { deleteNoteUseCase(photoNote) }
                .onFailure { e -> _errorMessage.value = e.message ?: "Failed to delete note" }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
