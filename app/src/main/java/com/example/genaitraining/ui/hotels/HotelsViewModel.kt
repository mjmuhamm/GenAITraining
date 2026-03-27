package com.example.genaitraining.ui.hotels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.genaitraining.domain.repository.HotelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HotelsViewModel @Inject constructor(
    private val repository: HotelRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HotelsState())
    val state: StateFlow<HotelsState> = _state

    fun handleIntent(intent: HotelsIntent) {
        when (intent) {
            is HotelsIntent.LoadHotels -> loadHotels()
        }
    }

    private fun loadHotels() {
        viewModelScope.launch {
            repository.getHotels()
                .onStart { _state.update { it.copy(isLoading = true) } }
                .catch { e ->
                    _state.update { it.copy(isLoading = false, error = e.message) }
                }
                .collect { hotels ->
                    _state.update { it.copy(hotels = hotels, isLoading = false, error = null) }
                }
        }
    }
}
