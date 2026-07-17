package com.classnotes.ai.data.repository

import com.classnotes.ai.data.local.dao.SubjectProfileDao
import com.classnotes.ai.data.local.entity.SubjectProfile
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubjectRepository @Inject constructor(
    private val dao: SubjectProfileDao
) {
    fun getAllProfiles(): Flow<List<SubjectProfile>> = dao.getAllProfiles()

    suspend fun getProfileById(id: Long): SubjectProfile? = dao.getProfileById(id)

    suspend fun insertProfile(profile: SubjectProfile): Long = dao.insertProfile(profile)

    suspend fun updateProfile(profile: SubjectProfile) = dao.updateProfile(profile)

    suspend fun deleteProfileById(id: Long) = dao.deleteProfileById(id)

    suspend fun getProfileCount(): Long = dao.getProfileCount()
}
