package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloClient
import com.example.genaitraining.AllTrailsQuery
import com.example.genaitraining.SetTrailStatusMutation
import com.example.genaitraining.TrailStatusChangedSubscription
import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.TrailRepository
import com.example.genaitraining.type.TrailStatus as ApolloTrailStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrailRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
) : TrailRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _trails = MutableStateFlow<List<Trail>>(emptyList())

    init {
        observeSubscription()
    }

    override fun getTrails(): Flow<List<Trail>> = flow {
        val response = apolloClient.query(AllTrailsQuery()).execute()
        val initialTrails = response.data?.allTrails?.map { it.toDomain() } ?: emptyList()
        _trails.value = initialTrails
        emitAll(_trails)
    }

    private fun observeSubscription() {
        repositoryScope.launch {
            apolloClient.subscription(TrailStatusChangedSubscription())
                .toFlow()
                .mapNotNull { it.data?.trailStatusChange }
                .collect { updated ->
                    updateLocalTrail(updated.id ?: "", updated.status?.toDomainStatus() ?: TrailStatus.CLOSED)
                }
        }
    }

    override suspend fun updateTrailStatus(id: String, status: TrailStatus) {
        val response = apolloClient.mutation(
            SetTrailStatusMutation(id, status.toApolloStatus())
        ).execute()

        response.data?.setTrailStatus?.let { updated ->
            updateLocalTrail(updated.id ?: "", updated.status?.toDomainStatus() ?: TrailStatus.CLOSED)
        }
    }

    private fun updateLocalTrail(id: String, status: TrailStatus) {
        _trails.update { currentTrails ->
            currentTrails.map { trail ->
                if (trail.id == id) trail.copy(status = status) else trail
            }
        }
    }

    private fun AllTrailsQuery.AllTrail.toDomain() = Trail(
        id = id ?: "",
        name = name,
        status = status?.toDomainStatus() ?: TrailStatus.CLOSED,
        difficulty = difficulty,
        groomed = groomed,
        trees = trees,
        night = night
    )

    private fun ApolloTrailStatus.toDomainStatus(): TrailStatus = when (this) {
        ApolloTrailStatus.OPEN -> TrailStatus.OPEN
        ApolloTrailStatus.CLOSED -> TrailStatus.CLOSED
        else -> TrailStatus.CLOSED
    }

    private fun TrailStatus.toApolloStatus(): ApolloTrailStatus = when (this) {
        TrailStatus.OPEN -> ApolloTrailStatus.OPEN
        TrailStatus.CLOSED -> ApolloTrailStatus.CLOSED
    }
}
