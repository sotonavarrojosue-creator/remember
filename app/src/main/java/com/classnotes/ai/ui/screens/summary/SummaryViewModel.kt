package com.classnotes.ai.ui.screens.summary

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classnotes.ai.data.local.entity.Recording
import com.classnotes.ai.data.local.entity.SubjectProfile
import com.classnotes.ai.data.repository.NvidiaRepository
import com.classnotes.ai.data.repository.RecordingRepository
import com.classnotes.ai.data.repository.SubjectRepository
import com.classnotes.ai.data.remote.dto.NvidiaFreeModels
import com.classnotes.ai.ui.screens.settings.SettingsViewModel
import com.classnotes.ai.util.MarkdownExporter
import com.classnotes.ai.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SummaryUiState(
    val recording: Recording? = null,
    val subject: SubjectProfile? = null,
    val showTranscript: Boolean = false,
    val editedSummary: String = "",
    val isGeneratingSummary: Boolean = false,
    val isExporting: Boolean = false,
    val exportSuccess: Boolean = false,
    val exportPath: String? = null,
    val error: String? = null
)

@HiltViewModel
class SummaryViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val subjectRepository: SubjectRepository,
    private val nvidiaRepository: NvidiaRepository,
    private val prefs: SharedPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SummaryUiState())
    val uiState: StateFlow<SummaryUiState> = _uiState.asStateFlow()

    fun loadRecording(recordingId: Long) {
        viewModelScope.launch {
            val recording = recordingRepository.getRecordingById(recordingId)
            if (recording != null) {
                val subject = subjectRepository.getProfileById(recording.subjectProfileId)
                _uiState.value = SummaryUiState(
                    recording = recording,
                    subject = subject,
                    editedSummary = recording.summary.ifBlank { "" }
                )
            }
        }
    }

    fun toggleView() {
        _uiState.value = _uiState.value.copy(showTranscript = !_uiState.value.showTranscript)
    }

    fun updateEditedSummary(text: String) {
        _uiState.value = _uiState.value.copy(editedSummary = text)
    }

    fun generateSummary() {
        val recording = _uiState.value.recording ?: return
        val subject = _uiState.value.subject ?: return

        if (recording.transcript.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "No hay transcripción para resumir")
            return
        }

        val apiKey = prefs.getString("nvidia_api_key", "") ?: ""
        if (apiKey.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Configurá tu API Key de NVIDIA en Ajustes primero")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGeneratingSummary = true, error = null)

            val modelId = prefs.getString(
                SettingsViewModel.PREF_NVIDIA_MODEL,
                NvidiaFreeModels.default.id
            ) ?: NvidiaFreeModels.default.id

            when (val result = nvidiaRepository.generateSummary(
                materia = subject.name,
                profesor = subject.teacherName,
                fecha = MarkdownExporter.formatDate(recording.createdAt),
                duracion = MarkdownExporter.formatDuration(recording.durationSeconds),
                transcripcion = recording.transcript,
                modelId = modelId
            )) {
                is Resource.Success -> {
                    recordingRepository.updateSummary(recording.id, result.data)
                    _uiState.value = _uiState.value.copy(
                        isGeneratingSummary = false,
                        editedSummary = result.data,
                        recording = _uiState.value.recording?.copy(summary = result.data)
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isGeneratingSummary = false,
                        error = result.message
                    )
                }
                else -> {}
            }
        }
    }

    fun exportMarkdown(context: android.content.Context) {
        val recording = _uiState.value.recording ?: return
        val subject = _uiState.value.subject ?: return
        val content = _uiState.value.editedSummary.ifBlank { recording.transcript }

        val exportTreeUri = prefs.getString(SettingsViewModel.PREF_EXPORT_TREE_URI, null)
            ?.let { android.net.Uri.parse(it) }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isExporting = true, error = null)

            val result = MarkdownExporter.export(
                context = context,
                materia = subject.name,
                content = content,
                exportTreeUri = exportTreeUri
            )

            result.fold(
                onSuccess = { path ->
                    recordingRepository.markAsExported(recording.id)
                    _uiState.value = _uiState.value.copy(
                        isExporting = false,
                        exportSuccess = true,
                        exportPath = path
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isExporting = false,
                        error = "Error al exportar: ${error.message}"
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun resetExportState() {
        _uiState.value = _uiState.value.copy(exportSuccess = false, exportPath = null)
    }
}
