package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.TrailRepository
import javax.inject.Inject

class UpdateTrailStatusUseCase @Inject constructor(
    private val trailRepository: TrailRepository
) {
    suspend operator fun invoke(id: String, status: TrailStatus) {
        trailRepository.updateTrailStatus(id, status)
    }
}
