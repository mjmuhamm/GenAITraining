package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.LiftRepository
import javax.inject.Inject

class UpdateLiftStatusUseCase @Inject constructor(
    private val liftRepository: LiftRepository
) {
    suspend operator fun invoke(id: String, status: LiftStatus) {
        liftRepository.updateLiftStatus(id, status)
    }
}
