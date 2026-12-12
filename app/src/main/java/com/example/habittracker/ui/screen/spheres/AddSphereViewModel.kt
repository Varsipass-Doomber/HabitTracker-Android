package com.example.habittracker.ui.screen.spheres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.habittracker.domain.model.SphereEntity
import com.example.habittracker.domain.repository.SphereRepository
import com.example.habittracker.domain.repository.TaskRepository
import com.example.habittracker.ui.screen.tasks.AddTaskViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SphereFormUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val colorHex: String = "#7B5A43",
    val isEditing: Boolean = false
)

class AddSphereViewModel(
    private val sphereRepository: SphereRepository,
    private val sphereId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(SphereFormUiState())
    val uiState: StateFlow<SphereFormUiState> = _uiState.asStateFlow()
    private var currentSphere: SphereEntity? = null

    init {
        if (sphereId != null) {
            viewModelScope.launch {
                val sphere = sphereRepository.getSphereByIdSuspend(sphereId)
                if (sphere != null) {
                    currentSphere = sphere
                    _uiState.value = SphereFormUiState(
                        isLoading = false,
                        name = sphere.name,
                        colorHex = sphere.colorHex,
                        isEditing = true
                    )
                }
            }
        } else {
            _uiState.value = SphereFormUiState(isLoading = false)
        }
    }

    fun saveSphere(name: String, colorHex: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            if (sphereId != null) {
                val sphere = sphereRepository.getSphereByIdSuspend(sphereId)
                if (sphere != null) {
                    sphereRepository.updateSphere(sphere.copy(name = name, colorHex = colorHex))
                }
            } else {
                sphereRepository.addSphere(SphereEntity(name = name, colorHex = colorHex))
            }
        }
    }

    fun deleteSphere() {
        currentSphere?.let { sphere ->
            viewModelScope.launch {
                sphereRepository.deleteSphere(sphere)
            }
        }
    }

    companion object {
        fun provideFactory(
            sphereRepository: SphereRepository,
            sphereId: Long? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AddSphereViewModel(sphereRepository, sphereId) as T
            }
        }
    }
}