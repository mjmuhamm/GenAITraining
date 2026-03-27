package com.example.genaitraining.ui.lifts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.usecase.GetLiftsUseCase
import com.example.genaitraining.domain.usecase.UpdateLiftStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiftsViewModel @Inject constructor(
    private val getLiftsUseCase: GetLiftsUseCase,
    private val updateLiftStatusUseCase: UpdateLiftStatusUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LiftsState())
    val state: StateFlow<LiftsState> = _state

    private val _effect = MutableSharedFlow<LiftsEffect>()
    val effect: SharedFlow<LiftsEffect> = _effect

    private var observationJob: Job? = null

    fun handleIntent(intent: LiftsIntent) {
        when (intent) {
            is LiftsIntent.LoadLifts -> observeLifts()
            is LiftsIntent.UpdateLiftStatus -> updateStatus(intent.id, intent.status)
        }
    }

    private fun observeLifts() {
        if (observationJob?.isActive == true) return
        
        observationJob = viewModelScope.launch {
            getLiftsUseCase()
                .onStart { _state.update { it.copy(isLoading = true) } }
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                    _effect.emit(LiftsEffect.ShowError(e.message ?: "Unknown error"))
                }
                .collect { lifts ->
                    _state.update { it.copy(lifts = lifts, isLoading = false, error = null) }
                }
        }
    }

    private fun updateStatus(id: String, status: com.example.genaitraining.domain.model.LiftStatus) {
        viewModelScope.launch {
            try {
                updateLiftStatusUseCase(id, status)
            } catch (e: Exception) {
                _effect.emit(LiftsEffect.ShowError("Failed to update status: ${e.message}"))
            }
        }
    }
}
