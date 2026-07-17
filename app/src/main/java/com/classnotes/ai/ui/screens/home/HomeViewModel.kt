package com.classnotes.ai.ui.screens.home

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

data class HomeUiState(
    val profiles: List<SubjectProfile> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val subjectRepository: SubjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProfiles()
    }

    private fun loadProfiles() {
        viewModelScope.launch {
            subjectRepository.getAllProfiles().collect { profiles ->
                _uiState.value = HomeUiState(
                    profiles = profiles,
                    isLoading = false
                )
            }
        }
    }

    fun deleteProfile(id: Long) {
        viewModelScope.launch {
            subjectRepository.deleteProfileById(id)
        }
    }

    fun getProfileCount(): Int = _uiState.value.profiles.size
}
