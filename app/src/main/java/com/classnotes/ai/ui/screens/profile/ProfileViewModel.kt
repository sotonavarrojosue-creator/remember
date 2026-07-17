package com.classnotes.ai.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classnotes.ai.data.local.entity.SubjectProfile
import com.classnotes.ai.data.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val name: String = "",
    val teacherName: String = "",
    val iconEmoji: String = "📚",
    val vaultSubfolder: String = "",
    val color: String = "#7C4DFF",
    val isEditing: Boolean = false,
    val editingId: Long? = null,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val availableIcons = listOf("🧪", "🔬", "⚡", "📐", "📖", "🌍", "💻", "🎨", "📊", "🔭")

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateTeacherName(teacherName: String) {
        _uiState.value = _uiState.value.copy(teacherName = teacherName)
    }

    fun updateIcon(icon: String) {
        _uiState.value = _uiState.value.copy(iconEmoji = icon)
    }

    fun updateVaultSubfolder(folder: String) {
        _uiState.value = _uiState.value.copy(vaultSubfolder = folder)
    }

    fun updateColor(color: String) {
        _uiState.value = _uiState.value.copy(color = color)
    }

    fun loadProfile(id: Long) {
        viewModelScope.launch {
            val profile = subjectRepository.getProfileById(id)
            if (profile != null) {
                _uiState.value = ProfileUiState(
                    name = profile.name,
                    teacherName = profile.teacherName,
                    iconEmoji = profile.iconEmoji,
                    vaultSubfolder = profile.vaultSubfolder,
                    color = profile.color,
                    isEditing = true,
                    editingId = profile.id
                )
            }
        }
    }

    fun saveProfile() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.value = state.copy(error = "El nombre de la materia es obligatorio")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)

            val profile = SubjectProfile(
                id = state.editingId ?: 0,
                name = state.name.trim(),
                teacherName = state.teacherName.trim(),
                iconEmoji = state.iconEmoji,
                vaultSubfolder = state.vaultSubfolder.ifBlank { state.name.trim() },
                color = state.color
            )

            if (state.isEditing && state.editingId != null) {
                subjectRepository.updateProfile(profile)
            } else {
                subjectRepository.insertProfile(profile)
            }

            _uiState.value = _uiState.value.copy(isSaving = false, saveSuccess = true)
        }
    }

    fun resetState() {
        _uiState.value = ProfileUiState()
    }
}
