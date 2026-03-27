package com.example.genaitraining.domain.repository

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import kotlinx.coroutines.flow.Flow

interface TrailRepository {
    fun getTrails(): Flow<List<Trail>>
    suspend fun updateTrailStatus(id: String, status: TrailStatus)
}
