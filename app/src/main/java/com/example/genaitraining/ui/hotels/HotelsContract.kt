package com.example.genaitraining.ui.hotels

import com.example.genaitraining.domain.model.Hotel

data class HotelsState(
    val hotels: List<Hotel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class HotelsIntent {
    object LoadHotels : HotelsIntent()
}

sealed class HotelsEffect {
    data class ShowError(val message: String) : HotelsEffect()
}
