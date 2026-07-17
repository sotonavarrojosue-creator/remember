package com.classnotes.ai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subject_profiles")
data class SubjectProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val teacherName: String,
    val iconEmoji: String,
    val vaultSubfolder: String,
    val color: String,
    val createdAt: Long = System.currentTimeMillis()
)
