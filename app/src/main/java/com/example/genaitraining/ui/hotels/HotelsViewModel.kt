package com.example.genaitraining.ui.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.usecase.GetHotelsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotelsViewModel @Inject constructor(
    private val getHotelsUseCase: GetHotelsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HotelsState())
    val state: StateFlow<HotelsState> = _state

    private val _effect = MutableSharedFlow<HotelsEffect>()
    val effect: SharedFlow<HotelsEffect> = _effect

    private var observationJob: Job? = null

    fun handleIntent(intent: HotelsIntent) {
        when (intent) {
            is HotelsIntent.LoadHotels -> observeHotels()
        }
    }

    private fun observeHotels() {
        if (observationJob?.isActive == true) return

        observationJob = viewModelScope.launch {
            getHotelsUseCase()
                .onStart { _state.update { it.copy(isLoading = true) } }
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                    _effect.emit(HotelsEffect.ShowError(e.message ?: "Unknown error"))
                }
                .collect { hotels ->
                    _state.update { it.copy(hotels = hotels, isLoading = false, error = null) }
                }
        }
    }
}
