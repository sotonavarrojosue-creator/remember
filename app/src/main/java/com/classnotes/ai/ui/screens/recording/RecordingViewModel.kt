package com.classnotes.ai.ui.screens.recording

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.classnotes.ai.data.local.entity.Recording
import com.classnotes.ai.data.local.entity.SubjectProfile
import com.classnotes.ai.data.repository.RecordingRepository
import com.classnotes.ai.data.repository.SubjectRepository
import com.classnotes.ai.service.RecordingService
import com.classnotes.ai.service.SpeechRecognitionHelper
import com.classnotes.ai.util.MarkdownExporter
import com.classnotes.ai.worker.SummaryWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class RecordingUiState(
    val subject: SubjectProfile? = null,
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Int = 0,
    val transcript: String = "",
    val partialTranscript: String = "",
    val recordingId: Long? = null,
    val error: String? = null,
    val showPermissionDenied: Boolean = false
)

@HiltViewModel
class RecordingViewModel @Inject constructor(
    private val recordingRepository: RecordingRepository,
    private val subjectRepository: SubjectRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = _uiState.asStateFlow()

    private var speechHelper: SpeechRecognitionHelper? = null
    private var currentRecordingId: Long = savedStateHandle.get<Long>("currentRecordingId") ?: -1L
    private var appContext: Context? = null

    init {
        val savedElapsed = savedStateHandle.get<Int>("elapsedSeconds") ?: 0
        val savedTranscript = savedStateHandle.get<String>("transcript") ?: ""
        val savedRecordingId = savedStateHandle.get<Long>("recordingId")
        if (savedRecordingId != null && savedRecordingId > 0) {
            currentRecordingId = savedRecordingId
            _uiState.value = _uiState.value.copy(
                recordingId = savedRecordingId,
                elapsedSeconds = savedElapsed,
                transcript = savedTranscript
            )
        }
    }

    fun loadSubject(subjectId: Long) {
        viewModelScope.launch {
            val subject = subjectRepository.getProfileById(subjectId)
            _uiState.value = _uiState.value.copy(subject = subject)
        }
    }

    fun startRecording(context: Context) {
        if (!hasRequiredPermissions(context)) {
            _uiState.value = _uiState.value.copy(showPermissionDenied = true)
            return
        }

        viewModelScope.launch {
            try {
                val subject = _uiState.value.subject ?: return@launch

                val recording = Recording(
                    subjectProfileId = subject.id,
                    title = "${subject.name} - ${MarkdownExporter.formatDate(System.currentTimeMillis())}",
                    durationSeconds = 0
                )
                currentRecordingId = recordingRepository.insertRecording(recording)
                if (currentRecordingId == -1L) {
                    _uiState.value = _uiState.value.copy(error = "Error: no se pudo crear la grabación")
                    return@launch
                }
                savedStateHandle["currentRecordingId"] = currentRecordingId
                savedStateHandle["recordingId"] = currentRecordingId
                _uiState.value = _uiState.value.copy(recordingId = currentRecordingId)

                startForegroundService(context)
                startSpeechRecognition(context)

                _uiState.value = _uiState.value.copy(isRecording = true)

                startTimer()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = "Error al iniciar grabación: ${e.message}")
                stopForegroundService(context)
            }
        }
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_uiState.value.isRecording && !_uiState.value.isPaused) {
                delay(1000)
                val current = _uiState.value.elapsedSeconds
                _uiState.value = _uiState.value.copy(elapsedSeconds = current + 1)
                savedStateHandle["elapsedSeconds"] = current + 1
            }
        }
    }

    private fun startForegroundService(context: Context) {
        appContext = context.applicationContext
        val intent = Intent(context, RecordingService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    private fun stopForegroundService(context: Context) {
        val intent = Intent(context, RecordingService::class.java)
        context.stopService(intent)
    }

    private fun startSpeechRecognition(context: Context) {
        speechHelper = SpeechRecognitionHelper(context)
        speechHelper?.startListening(
            onPartialResult = { text ->
                _uiState.value = _uiState.value.copy(partialTranscript = text)
            },
            onFinalResult = { text ->
                val current = _uiState.value.transcript
                val separator = if (current.isBlank()) "" else " "
                val newTranscript = "$current$separator$text"
                _uiState.value = _uiState.value.copy(
                    transcript = newTranscript,
                    partialTranscript = ""
                )
                savedStateHandle["transcript"] = newTranscript
                updateTranscriptInDb()
            },
            onError = { error ->
                _uiState.value = _uiState.value.copy(error = error)
            }
        )
    }

    private fun updateTranscriptInDb() {
        viewModelScope.launch {
            if (currentRecordingId != -1L) {
                recordingRepository.updateTranscript(
                    currentRecordingId,
                    _uiState.value.transcript
                )
            }
        }
    }

    fun pauseRecording() {
        speechHelper?.stopListening()
        _uiState.value = _uiState.value.copy(isPaused = true)
    }

    fun resumeRecording(context: Context) {
        startSpeechRecognition(context)
        _uiState.value = _uiState.value.copy(isPaused = false)
        startTimer()
    }

    fun stopRecording(context: Context) {
        speechHelper?.stopListening()
        speechHelper = null
        stopForegroundService(context)

        val duration = _uiState.value.elapsedSeconds

        viewModelScope.launch {
            if (currentRecordingId != -1L) {
                val recording = recordingRepository.getRecordingById(currentRecordingId)
                if (recording != null) {
                    recordingRepository.updateRecording(
                        recording.copy(durationSeconds = duration)
                    )
                }
                enqueueSummaryWorker(context, currentRecordingId)
            }
        }

        _uiState.value = _uiState.value.copy(isRecording = false, isPaused = false)
    }

    private fun enqueueSummaryWorker(context: Context, recordingId: Long) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<SummaryWorker>()
            .setInputData(workDataOf("recording_id" to recordingId))
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context).enqueue(request)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null, showPermissionDenied = false)
    }

    private fun hasRequiredPermissions(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCleared() {
        super.onCleared()
        speechHelper?.stopListening()
        speechHelper = null
        appContext?.let { stopForegroundService(it) }
        appContext = null
    }
}
