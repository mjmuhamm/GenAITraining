package com.example.genaitraining.ui.lifts

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus

data class LiftsState(
    val lifts: List<Lift> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class LiftsIntent {
    object LoadLifts : LiftsIntent()
    data class UpdateLiftStatus(val id: String, val status: LiftStatus) : LiftsIntent()
}

sealed class LiftsEffect {
    data class ShowError(val message: String) : LiftsEffect()
}
