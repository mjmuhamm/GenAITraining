package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.example.genaitraining.AllLiftsQuery
import com.example.genaitraining.LiftStatusChangedSubscription
import com.example.genaitraining.SetLiftStatusMutation
import com.example.genaitraining.domain.model.LiftStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class LiftRepositoryImplTest {

    private val apolloClient: ApolloClient = mockk()
    private val testDispatcher = UnconfinedTestDispatcher()

    @Test
    fun `getLifts should fetch from apollo and emit list`() = runTest {
        // Given
        val mockApolloLift = AllLiftsQuery.AllLift(
            id = "1",
            name = "Test Lift",
            status = com.example.genaitraining.type.LiftStatus.OPEN,
            capacity = 4,
            night = false,
            elevationGain = 100
        )
        
        val mockData = AllLiftsQuery.Data(
            allLifts = listOf(mockApolloLift)
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = AllLiftsQuery(),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery { mockQueryCall.execute() } returns mockResponse

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        // When
        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        val result = repository.getLifts().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Test Lift", result[0].name)
        assertEquals(LiftStatus.OPEN, result[0].status)
    }

    @Test
    fun `updateLiftStatus should update local state`() = runTest {
        // Given
        val mockId = "1"
        val mockApolloLift = SetLiftStatusMutation.SetLiftStatus(
            id = mockId,
            name = "Updated Lift",
            status = com.example.genaitraining.type.LiftStatus.CLOSED
        )
        
        val mockData = SetLiftStatusMutation.Data(
            setLiftStatus = mockApolloLift
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = SetLiftStatusMutation(mockId, com.example.genaitraining.type.LiftStatus.CLOSED),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockMutationCall = mockk<ApolloCall<SetLiftStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetLiftStatusMutation>()) } returns mockMutationCall
        coEvery { mockMutationCall.execute() } returns mockResponse

        val initialLifts = AllLiftsQuery.Data(allLifts = listOf(
            AllLiftsQuery.AllLift("1", "Test", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
        ))
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery { mockQueryCall.execute() } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        repository.getLifts().first() // Load initial
        
        // When
        repository.updateLiftStatus(mockId, LiftStatus.CLOSED)
        val result = repository.getLifts().first()

        // Then
        assertEquals(LiftStatus.CLOSED, result[0].status)
    }

    @Test
    fun `subscription update should modify local state`() = runTest {
        // Given
        val mockId = "1"
        val mockSubUpdate = LiftStatusChangedSubscription.Data(
            liftStatusChange = LiftStatusChangedSubscription.LiftStatusChange(
                id = mockId,
                name = "Updated via Sub",
                status = com.example.genaitraining.type.LiftStatus.HOLD
            )
        )
        
        val mockSubResponse = ApolloResponse.Builder(
            operation = LiftStatusChangedSubscription(),
            requestUuid = UUID.randomUUID()
        ).data(mockSubUpdate).build()

        val initialLifts = AllLiftsQuery.Data(allLifts = listOf(
            AllLiftsQuery.AllLift("1", "Test", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
        ))
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery { mockQueryCall.execute() } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf(mockSubResponse)

        // When
        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        val result = repository.getLifts().first()

        // Then
        assertEquals(LiftStatus.HOLD, result[0].status)
    }

    @Test
    fun `getLifts should only load and subscribe once after initialization`() = runTest {
        val initialLifts = AllLiftsQuery.Data(
            allLifts = listOf(
                AllLiftsQuery.AllLift("1", "Test", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)

        repository.getLifts().first()
        repository.getLifts().first()

        coVerify(exactly = 1) { mockQueryCall.execute() }
        verify(exactly = 1) { apolloClient.subscription(any<LiftStatusChangedSubscription>()) }
    }

    @Test
    fun `getLifts should emit empty list when response data is null`() = runTest {
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)

        assertEquals(emptyList<com.example.genaitraining.domain.model.Lift>(), repository.getLifts().first())
    }

    @Test
    fun `getLifts should map null ids to empty strings`() = runTest {
        val mockData = AllLiftsQuery.Data(
            allLifts = listOf(
                AllLiftsQuery.AllLift(null, "No Id Lift", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(mockData).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)

        assertEquals("", repository.getLifts().first()[0].id)
    }

    @Test
    fun `updateLiftStatus with open should update target lift and preserve others`() = runTest {
        val initialLifts = AllLiftsQuery.Data(
            allLifts = listOf(
                AllLiftsQuery.AllLift("1", "Lift One", com.example.genaitraining.type.LiftStatus.CLOSED, 4, false, 100),
                AllLiftsQuery.AllLift("2", "Lift Two", com.example.genaitraining.type.LiftStatus.HOLD, 6, true, 200)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mutationData = SetLiftStatusMutation.Data(
            setLiftStatus = SetLiftStatusMutation.SetLiftStatus(
                id = "1",
                name = "Lift One",
                status = com.example.genaitraining.type.LiftStatus.OPEN
            )
        )
        val mockMutationCall = mockk<ApolloCall<SetLiftStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetLiftStatusMutation>()) } returns mockMutationCall
        coEvery {
            mockMutationCall.execute()
        } returns ApolloResponse.Builder(
            SetLiftStatusMutation("1", com.example.genaitraining.type.LiftStatus.OPEN),
            UUID.randomUUID()
        ).data(mutationData).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        repository.getLifts().first()

        repository.updateLiftStatus("1", LiftStatus.OPEN)
        val result = repository.getLifts().first()

        assertEquals(LiftStatus.OPEN, result.first { it.id == "1" }.status)
        assertEquals(LiftStatus.HOLD, result.first { it.id == "2" }.status)
    }

    @Test
    fun `updateLiftStatus with null response data should keep local state`() = runTest {
        val initialLifts = AllLiftsQuery.Data(
            allLifts = listOf(
                AllLiftsQuery.AllLift("1", "Lift One", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mockMutationCall = mockk<ApolloCall<SetLiftStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetLiftStatusMutation>()) } returns mockMutationCall
        coEvery {
            mockMutationCall.execute()
        } returns ApolloResponse.Builder(
            SetLiftStatusMutation("1", com.example.genaitraining.type.LiftStatus.CLOSED),
            UUID.randomUUID()
        ).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        repository.getLifts().first()

        repository.updateLiftStatus("1", LiftStatus.CLOSED)

        assertEquals(LiftStatus.OPEN, repository.getLifts().first()[0].status)
    }

    @Test
    fun `updateLiftStatus with null id should leave local state unchanged`() = runTest {
        val initialLifts = AllLiftsQuery.Data(
            allLifts = listOf(
                AllLiftsQuery.AllLift("1", "Lift One", com.example.genaitraining.type.LiftStatus.OPEN, 4, false, 100)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllLiftsQuery.Data>>()
        every { apolloClient.query(any<AllLiftsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllLiftsQuery(), UUID.randomUUID()).data(initialLifts).build()

        val mutationData = SetLiftStatusMutation.Data(
            setLiftStatus = SetLiftStatusMutation.SetLiftStatus(
                id = null,
                name = "Lift One",
                status = com.example.genaitraining.type.LiftStatus.CLOSED
            )
        )
        val mockMutationCall = mockk<ApolloCall<SetLiftStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetLiftStatusMutation>()) } returns mockMutationCall
        coEvery {
            mockMutationCall.execute()
        } returns ApolloResponse.Builder(
            SetLiftStatusMutation("1", com.example.genaitraining.type.LiftStatus.CLOSED),
            UUID.randomUUID()
        ).data(mutationData).build()

        val mockSubCall = mockk<ApolloCall<LiftStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<LiftStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = LiftRepositoryImpl(apolloClient, testDispatcher)
        repository.getLifts().first()

        repository.updateLiftStatus("1", LiftStatus.CLOSED)

        assertEquals(LiftStatus.OPEN, repository.getLifts().first()[0].status)
    }
}
