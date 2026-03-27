package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloClient
import com.example.genaitraining.AllLiftsQuery
import com.example.genaitraining.LiftStatusChangedSubscription
import com.example.genaitraining.SetLiftStatusMutation
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.LiftRepository
import com.example.genaitraining.type.LiftStatus as ApolloLiftStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiftRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
) : LiftRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _lifts = MutableStateFlow<List<Lift>>(emptyList())

    init {
        observeSubscription()
    }

    override fun getLifts(): Flow<List<Lift>> = flow {
        val response = apolloClient.query(AllLiftsQuery()).execute()
        val initialLifts = response.data?.allLifts?.map { it.toDomain() } ?: emptyList()
        _lifts.value = initialLifts
        emitAll(_lifts)
    }

    private fun observeSubscription() {
        repositoryScope.launch {
            apolloClient.subscription(LiftStatusChangedSubscription())
                .toFlow()
                .mapNotNull { it.data?.liftStatusChange }
                .collect { updated ->
                    updateLocalLift(updated.id ?: "", updated.status.toDomainStatus())
                }
        }
    }

    override suspend fun updateLiftStatus(id: String, status: LiftStatus) {
        val response = apolloClient.mutation(
            SetLiftStatusMutation(id, status.toApolloStatus())
        ).execute()

        // Optimistically update or use mutation result to ensure immediate UI feedback
        response.data?.setLiftStatus?.let { updated ->
            updateLocalLift(updated.id ?: "", updated.status.toDomainStatus())
        }
    }

    private fun updateLocalLift(id: String, status: LiftStatus) {
        _lifts.update { currentLifts ->
            currentLifts.map { lift ->
                if (lift.id == id) lift.copy(status = status) else lift
            }
        }
    }

    private fun AllLiftsQuery.AllLift.toDomain() = Lift(
        id = id ?: "",
        name = name,
        status = status.toDomainStatus(),
        capacity = capacity,
        night = night,
        elevationGain = elevationGain
    )

    private fun ApolloLiftStatus.toDomainStatus(): LiftStatus = when (this) {
        ApolloLiftStatus.OPEN -> LiftStatus.OPEN
        ApolloLiftStatus.HOLD -> LiftStatus.HOLD
        ApolloLiftStatus.CLOSED -> LiftStatus.CLOSED
        else -> LiftStatus.CLOSED
    }

    private fun LiftStatus.toApolloStatus(): ApolloLiftStatus = when (this) {
        LiftStatus.OPEN -> ApolloLiftStatus.OPEN
        LiftStatus.HOLD -> ApolloLiftStatus.HOLD
        LiftStatus.CLOSED -> ApolloLiftStatus.CLOSED
    }
}
