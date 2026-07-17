package com.classnotes.ai.ui.screens.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.classnotes.ai.data.remote.dto.NvidiaFreeModels
import com.classnotes.ai.data.remote.dto.NvidiaModel
import com.classnotes.ai.data.repository.NvidiaRepository
import com.classnotes.ai.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val apiKey: String = "",
    val saved: Boolean = false,
    val hasKey: Boolean = false,
    val error: String? = null,
    val selectedModelId: String = NvidiaFreeModels.default.id,
    val availableModels: List<NvidiaModel> = NvidiaFreeModels.models,
    val modelsLoading: Boolean = false,
    val exportFolderLabel: String = DEFAULT_EXPORT_LABEL
)

private const val DEFAULT_EXPORT_LABEL = "Downloads/ClassNotes AI (por defecto)"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: SharedPreferences,
    private val nvidiaRepository: NvidiaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    companion object {
        const val PREF_NVIDIA_API_KEY = "nvidia_api_key"
        const val PREF_NVIDIA_MODEL = "nvidia_model_id"
        const val PREF_EXPORT_TREE_URI = "export_tree_uri"
        const val PREF_EXPORT_LABEL = "export_folder_label"
    }

    init {
        loadSettings()
        refreshAvailableModels()
    }

    private fun loadSettings() {
        val key = prefs.getString(PREF_NVIDIA_API_KEY, "") ?: ""
        val modelId = prefs.getString(PREF_NVIDIA_MODEL, NvidiaFreeModels.default.id)
            ?: NvidiaFreeModels.default.id
        val exportLabel = prefs.getString(PREF_EXPORT_LABEL, DEFAULT_EXPORT_LABEL)
            ?: DEFAULT_EXPORT_LABEL
        _uiState.value = _uiState.value.copy(
            apiKey = key,
            hasKey = key.isNotBlank(),
            selectedModelId = modelId,
            exportFolderLabel = exportLabel
        )
    }

    /** Guarda la carpeta de exportación elegida por el usuario vía SAF. */
    fun setExportFolder(uriString: String, label: String) {
        prefs.edit()
            .putString(PREF_EXPORT_TREE_URI, uriString)
            .putString(PREF_EXPORT_LABEL, label)
            .apply()
        _uiState.value = _uiState.value.copy(exportFolderLabel = label)
    }

    /** Restablece la exportación al comportamiento por defecto (Downloads/ClassNotes AI). */
    fun resetExportFolder() {
        prefs.edit()
            .remove(PREF_EXPORT_TREE_URI)
            .remove(PREF_EXPORT_LABEL)
            .apply()
        _uiState.value = _uiState.value.copy(exportFolderLabel = DEFAULT_EXPORT_LABEL)
    }

    /**
     * Trae la lista viva de modelos desde NVIDIA y la cruza con la lista curada.
     * Si no hay API key o falla la red, deja la lista fija como respaldo (Configuración
     * sigue usable offline).
     */
    fun refreshAvailableModels() {
        val key = prefs.getString(PREF_NVIDIA_API_KEY, "") ?: ""
        if (key.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(modelsLoading = true)
            when (val result = nvidiaRepository.fetchAvailableModelIds()) {
                is Resource.Success -> {
                    val liveIds = result.data.orEmpty().toSet()
                    val curated = NvidiaFreeModels.models.filter { it.id in liveIds }
                    val curatedIds = NvidiaFreeModels.models.map { it.id }.toSet()
                    val extras = liveIds
                        .filter { it !in curatedIds }
                        .sorted()
                        .map { id ->
                            NvidiaModel(
                                id = id,
                                displayName = id.substringAfterLast("/"),
                                description = "Modelo disponible en NVIDIA NIM.",
                                contextLength = 0
                            )
                        }
                    val merged = (curated + extras).ifEmpty { NvidiaFreeModels.models }
                    _uiState.value = _uiState.value.copy(
                        availableModels = merged,
                        modelsLoading = false
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        availableModels = NvidiaFreeModels.models,
                        modelsLoading = false
                    )
                }
                is Resource.Loading -> Unit
            }
        }
    }

    fun updateApiKey(key: String) {
        _uiState.value = _uiState.value.copy(apiKey = key, saved = false, error = null)
    }

    fun saveApiKey() {
        val key = _uiState.value.apiKey.trim()
        if (key.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "La API key no puede estar vacía")
            return
        }
        if (!key.startsWith("nvapi-")) {
            _uiState.value = _uiState.value.copy(error = "La API key debe comenzar con nvapi-")
            return
        }
        prefs.edit().putString(PREF_NVIDIA_API_KEY, key).apply()
        _uiState.value = _uiState.value.copy(saved = true, hasKey = true, error = null)
        refreshAvailableModels()
    }

    fun clearApiKey() {
        prefs.edit().remove(PREF_NVIDIA_API_KEY).apply()
        _uiState.value = SettingsUiState(selectedModelId = _uiState.value.selectedModelId)
    }

    fun selectModel(modelId: String) {
        prefs.edit().putString(PREF_NVIDIA_MODEL, modelId).apply()
        _uiState.value = _uiState.value.copy(selectedModelId = modelId)
    }

    fun clearSaved() {
        _uiState.value = _uiState.value.copy(saved = false)
    }
}
