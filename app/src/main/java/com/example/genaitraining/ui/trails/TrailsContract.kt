package com.example.genaitraining.ui.trails

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus

data class TrailsState(
    val trails: List<Trail> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class TrailsIntent {
    object LoadTrails : TrailsIntent()
    data class UpdateTrailStatus(val id: String, val status: TrailStatus) : TrailsIntent()
}

sealed class TrailsEffect {
    data class ShowError(val message: String) : TrailsEffect()
}
