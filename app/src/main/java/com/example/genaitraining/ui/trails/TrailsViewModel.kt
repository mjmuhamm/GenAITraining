package com.example.genaitraining.ui.trails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.usecase.GetTrailsUseCase
import com.example.genaitraining.domain.usecase.UpdateTrailStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TrailsViewModel @Inject constructor(
    private val getTrailsUseCase: GetTrailsUseCase,
    private val updateTrailStatusUseCase: UpdateTrailStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TrailsState())
    val state: StateFlow<TrailsState> = _state

    private val _effect = MutableSharedFlow<TrailsEffect>()
    val effect: SharedFlow<TrailsEffect> = _effect

    private var observationJob: Job? = null

    fun handleIntent(intent: TrailsIntent) {
        when (intent) {
            is TrailsIntent.LoadTrails -> observeTrails()
            is TrailsIntent.UpdateTrailStatus -> updateStatus(intent.id, intent.status)
        }
    }

    private fun observeTrails() {
        if (observationJob?.isActive == true) return

        observationJob = viewModelScope.launch {
            getTrailsUseCase()
                .onStart { _state.update { it.copy(isLoading = true) } }
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                    _effect.emit(TrailsEffect.ShowError(e.message ?: "Unknown error"))
                }
                .collect { trails ->
                    _state.update { it.copy(trails = trails, isLoading = false, error = null) }
                }
        }
    }

    private fun updateStatus(id: String, status: com.example.genaitraining.domain.model.TrailStatus) {
        viewModelScope.launch {
            try {
                updateTrailStatusUseCase(id, status)
            } catch (e: Exception) {
                _effect.emit(TrailsEffect.ShowError("Failed to update status: ${e.message}"))
            }
        }
    }
}
