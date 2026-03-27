package com.example.genaitraining.domain.repository

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import kotlinx.coroutines.flow.Flow

interface LiftRepository {
    fun getLifts(): Flow<List<Lift>>
    suspend fun updateLiftStatus(id: String, status: LiftStatus)
}
