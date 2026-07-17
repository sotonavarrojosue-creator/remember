package com.classnotes.ai.data.repository

import com.classnotes.ai.data.local.dao.RecordingDao
import com.classnotes.ai.data.local.entity.Recording
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordingRepository @Inject constructor(
    private val dao: RecordingDao
) {
    fun getAllRecordings(): Flow<List<Recording>> = dao.getAllRecordings()

    fun getRecordingsBySubject(subjectId: Long): Flow<List<Recording>> =
        dao.getRecordingsBySubject(subjectId)

    suspend fun getRecordingById(id: Long): Recording? = dao.getRecordingById(id)

    suspend fun insertRecording(recording: Recording): Long = dao.insertRecording(recording)

    suspend fun updateRecording(recording: Recording) = dao.updateRecording(recording)

    suspend fun updateSummary(id: Long, summary: String) = dao.updateSummary(id, summary)

    suspend fun updateTranscript(id: Long, transcript: String) = dao.updateTranscript(id, transcript)

    suspend fun markAsExported(id: Long) = dao.markAsExported(id)

    suspend fun getPendingExports(): List<Recording> = dao.getPendingExports()
}
