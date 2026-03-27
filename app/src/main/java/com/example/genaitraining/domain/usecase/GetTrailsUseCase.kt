package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.repository.TrailRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTrailsUseCase @Inject constructor(
    private val trailRepository: TrailRepository
) {
    operator fun invoke(): Flow<List<Trail>> = trailRepository.getTrails()
}
