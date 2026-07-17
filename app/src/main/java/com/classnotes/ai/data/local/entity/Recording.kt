package com.classnotes.ai.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "recordings",
    foreignKeys = [
        ForeignKey(
            entity = SubjectProfile::class,
            parentColumns = ["id"],
            childColumns = ["subjectProfileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectProfileId")]
)
data class Recording(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectProfileId: Long,
    val title: String = "",
    val transcript: String = "",
    val summary: String = "",
    val markdownFilePath: String = "",
    val durationSeconds: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val exportedToObsidian: Boolean = false
)
