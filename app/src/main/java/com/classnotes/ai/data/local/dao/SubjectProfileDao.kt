package com.classnotes.ai.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.classnotes.ai.data.local.entity.SubjectProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectProfileDao {

    @Query("SELECT * FROM subject_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<SubjectProfile>>

    @Query("SELECT * FROM subject_profiles WHERE id = :id")
    suspend fun getProfileById(id: Long): SubjectProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SubjectProfile): Long

    @Update
    suspend fun updateProfile(profile: SubjectProfile)

    @Query("DELETE FROM subject_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: Long)

    @Query("SELECT COUNT(*) FROM subject_profiles")
    suspend fun getProfileCount(): Long
}
