package com.classnotes.ai.worker

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.classnotes.ai.data.remote.dto.NvidiaFreeModels
import com.classnotes.ai.data.repository.NvidiaRepository
import com.classnotes.ai.data.repository.RecordingRepository
import com.classnotes.ai.data.repository.SubjectRepository
import com.classnotes.ai.ui.screens.settings.SettingsViewModel
import com.classnotes.ai.util.MarkdownExporter
import com.classnotes.ai.util.Resource
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SummaryWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val nvidiaRepository: NvidiaRepository,
    private val recordingRepository: RecordingRepository,
    private val subjectRepository: SubjectRepository,
    private val prefs: SharedPreferences
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val TAG = "SummaryWorker"
    }

    override suspend fun doWork(): Result {
        val recordingId = inputData.getLong("recording_id", -1L)
        if (recordingId == -1L) return Result.failure()

        return try {
            val recording = recordingRepository.getRecordingById(recordingId)
                ?: return Result.failure()

            if (recording.transcript.isBlank()) {
                Log.w(TAG, "Recording $recordingId has no transcript, skipping summary")
                return Result.failure()
            }

            val subject = subjectRepository.getProfileById(recording.subjectProfileId)
                ?: return Result.failure()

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
                    recordingRepository.updateSummary(recordingId, result.data)
                    Log.d(TAG, "Summary generated successfully with model $modelId")
                    Result.success()
                }
                is Resource.Error -> {
                    Log.e(TAG, "Error generating summary: ${result.message}")
                    if (result.message.contains("401") || result.message.contains("API Key")) {
                        Result.failure()
                    } else {
                        Result.retry()
                    }
                }
                else -> Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Worker failed", e)
            Result.retry()
        }
    }
}
