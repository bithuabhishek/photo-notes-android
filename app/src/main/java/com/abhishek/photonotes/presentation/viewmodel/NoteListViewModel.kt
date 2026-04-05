package com.abhishek.photonotes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.model.SortOrder
import com.abhishek.photonotes.domain.usecase.DeleteNoteUseCase
import com.abhishek.photonotes.domain.usecase.GetAllNotesUseCase
import com.abhishek.photonotes.domain.usecase.SearchNotesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteListUiState(
    val notes: List<PhotoNote> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_DESC,
    val isLoading: Boolean = false,
    val error: String? = null
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class NoteListViewModel @Inject constructor(
    private val getAllNotesUseCase: GetAllNotesUseCase,
    private val searchNotesUseCase: SearchNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DATE_DESC)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    // Search flow: debounce to avoid hitting DB on every keystroke
    private val notesFlow = _searchQuery
        .debounce(300L)
        .flatMapLatest { query ->
            if (query.isBlank()) getAllNotesUseCase()
            else searchNotesUseCase(query)
        }
        // BUG FIX: catch DB/flow errors so the app doesn't crash silently
        .catch { e ->
            emit(emptyList())
            _errorMessage.value = e.message ?: "Something went wrong loading notes"
        }

    private val _errorMessage = MutableStateFlow<String?>(null)

    // Combine notes + sort; any change to either rebuilds the UI state
    val uiState: StateFlow<NoteListUiState> = combine(
        notesFlow,
        _sortOrder,
        _errorMessage
    ) { notes, sortOrder, error ->
        NoteListUiState(
            notes       = notes.applySortOrder(sortOrder),
            searchQuery = _searchQuery.value,
            sortOrder   = sortOrder,
            error       = error
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState(isLoading = true)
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
                .onFailure { e ->
                    _errorMessage.value = e.message ?: "Failed to delete note"
                }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun List<PhotoNote>.applySortOrder(order: SortOrder): List<PhotoNote> =
        when (order) {
            SortOrder.DATE_DESC -> sortedByDescending { it.createdAt }
            SortOrder.DATE_ASC  -> sortedBy { it.createdAt }
            SortOrder.NAME_ASC  -> sortedBy { it.note.trim().lowercase() }
            SortOrder.NAME_DESC -> sortedByDescending { it.note.trim().lowercase() }
        }
}
