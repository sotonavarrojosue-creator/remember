package com.classnotes.ai.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classnotes.ai.data.repository.RecordingRepository
import com.classnotes.ai.data.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryItem(
    val recordingId: Long,
    val title: String,
    val subjectName: String,
    val subjectIcon: String,
    val createdAt: Long,
    val durationSeconds: Int,
    val hasSummary: Boolean
)

data class HistoryUiState(
    val items: List<HistoryItem> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            recordingRepository.getAllRecordings().collect { recordings ->
                val subjects = recordings
                    .map { it.subjectProfileId }
                    .distinct()
                    .associateWith { subjectRepository.getProfileById(it) }

                val items = recordings.map { rec ->
                    val subject = subjects[rec.subjectProfileId]
                    HistoryItem(
                        recordingId = rec.id,
                        title = rec.title.ifBlank { subject?.name ?: "Grabación" },
                        subjectName = subject?.name ?: "Materia eliminada",
                        subjectIcon = subject?.iconEmoji ?: "📄",
                        createdAt = rec.createdAt,
                        durationSeconds = rec.durationSeconds,
                        hasSummary = rec.summary.isNotBlank()
                    )
                }
                _uiState.value = HistoryUiState(items = items, isLoading = false)
            }
        }
    }
}
