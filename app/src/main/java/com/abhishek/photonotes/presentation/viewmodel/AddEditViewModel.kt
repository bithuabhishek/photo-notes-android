package com.abhishek.photonotes.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abhishek.photonotes.data.utils.ExifExtractor
import com.abhishek.photonotes.data.utils.ImageCompressor
import com.abhishek.photonotes.domain.model.ExifData
import com.abhishek.photonotes.domain.model.PhotoNote
import com.abhishek.photonotes.domain.usecase.GetNoteByIdUseCase
import com.abhishek.photonotes.domain.usecase.SaveNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditUiState(
    val noteId: Long = 0L,
    val imagePath: String? = null,
    val note: String = "",
    val exifData: ExifData? = null,
    val isEditMode: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val savedCount: Int = 0,
    val error: String? = null,
    val originalCreatedAt: Long = 0L
)

@HiltViewModel
class AddEditViewModel @Inject constructor(
    private val saveNoteUseCase: SaveNoteUseCase,
    private val getNoteByIdUseCase: GetNoteByIdUseCase,
    private val exifExtractor: ExifExtractor,
    private val imageCompressor: ImageCompressor,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditUiState())
    val uiState: StateFlow<AddEditUiState> = _uiState.asStateFlow()

    init {
        val noteId = savedStateHandle.get<Long>("noteId") ?: 0L
        if (noteId > 0L) loadExistingNote(noteId)
    }

    private fun loadExistingNote(noteId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                val note = getNoteByIdUseCase(noteId)
                if (note != null) {
                    _uiState.update {
                        it.copy(
                            noteId            = note.id,
                            imagePath         = note.imagePath,
                            note              = note.note,
                            exifData          = ExifData(note.captureDate, note.latitude, note.longitude),
                            isEditMode        = true,
                            isLoading         = false,
                            originalCreatedAt = note.createdAt
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onNoteChange(text: String) {
        _uiState.update { it.copy(note = text) }
    }

    fun onImageSelected(uri: Uri) {
        processImage(
            compress = { imageCompressor.compressAndSave(uri) },
            exif     = { exifExtractor.extractFromUri(uri) }
        )
    }

    fun onMultipleImagesSelected(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, savedCount = 0) }
            var successCount = 0
            var lastError: String? = null
            uris.forEach { uri ->
                runCatching {
                    val path     = imageCompressor.compressAndSave(uri)
                    val exifData = exifExtractor.extractFromUri(uri)
                    saveNoteUseCase(
                        PhotoNote(
                            imagePath   = path,
                            note        = _uiState.value.note,
                            captureDate = exifData.captureDate,
                            latitude    = exifData.latitude,
                            longitude   = exifData.longitude
                        )
                    )
                    successCount++
                }.onFailure { e -> lastError = e.message }
            }
            _uiState.update {
                it.copy(
                    isLoading  = false,
                    isSaved    = successCount > 0,
                    savedCount = successCount,
                    error      = if (successCount == 0) lastError else null
                )
            }
        }
    }

    fun onCameraImageCaptured(uri: Uri) {
        processImage(
            compress = { imageCompressor.compressAndSave(uri) },
            exif     = { exifExtractor.extractFromUri(uri) }
        )
    }

    private fun processImage(compress: suspend () -> String, exif: suspend () -> ExifData) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                val path     = compress()
                val exifData = exif()
                _uiState.update { it.copy(imagePath = path, exifData = exifData, isLoading = false) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun saveNote() {
        val state     = _uiState.value
        val imagePath = state.imagePath ?: run {
            _uiState.update { it.copy(error = "Please select an image first") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                saveNoteUseCase(
                    PhotoNote(
                        id          = state.noteId,
                        imagePath   = imagePath,
                        note        = state.note,
                        captureDate = state.exifData?.captureDate,
                        latitude    = state.exifData?.latitude,
                        longitude   = state.exifData?.longitude,
                        createdAt   = if (state.isEditMode) state.originalCreatedAt
                                      else System.currentTimeMillis()
                    )
                )
                _uiState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
