package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.repository.LiftRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLiftsUseCase @Inject constructor(
    private val liftRepository: LiftRepository
) {
    operator fun invoke(): Flow<List<Lift>> = liftRepository.getLifts()
}
