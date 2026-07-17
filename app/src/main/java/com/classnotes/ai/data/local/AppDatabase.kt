package com.classnotes.ai.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.classnotes.ai.data.local.dao.RecordingDao
import com.classnotes.ai.data.local.dao.SubjectProfileDao
import com.classnotes.ai.data.local.entity.Recording
import com.classnotes.ai.data.local.entity.SubjectProfile

@Database(
    entities = [SubjectProfile::class, Recording::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun subjectProfileDao(): SubjectProfileDao
    abstract fun recordingDao(): RecordingDao
}
