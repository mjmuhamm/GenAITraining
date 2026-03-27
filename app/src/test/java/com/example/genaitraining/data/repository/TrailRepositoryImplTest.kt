package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.example.genaitraining.AllTrailsQuery
import com.example.genaitraining.TrailStatusChangedSubscription
import com.example.genaitraining.SetTrailStatusMutation
import com.example.genaitraining.domain.model.TrailStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class TrailRepositoryImplTest {

    private val apolloClient: ApolloClient = mockk()
    private val testDispatcher = UnconfinedTestDispatcher()

    @Test
    fun `getTrails should fetch from apollo and emit list`() = runTest {
        // Given
        val mockApolloTrail = AllTrailsQuery.AllTrail(
            id = "1",
            name = "Test Trail",
            status = com.example.genaitraining.type.TrailStatus.OPEN,
            difficulty = "Intermediate",
            groomed = true,
            trees = false,
            night = false
        )
        
        val mockData = AllTrailsQuery.Data(
            allTrails = listOf(mockApolloTrail)
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = AllTrailsQuery(),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery { mockQueryCall.execute() } returns mockResponse

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        // When
        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)
        val result = repository.getTrails().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Test Trail", result[0].name)
        assertEquals(TrailStatus.OPEN, result[0].status)
    }

    @Test
    fun `updateTrailStatus should update local state when successful`() = runTest {
        // Given
        val mockId = "1"
        val mockApolloTrail = SetTrailStatusMutation.SetTrailStatus(
            id = mockId,
            name = "Updated Trail",
            status = com.example.genaitraining.type.TrailStatus.CLOSED
        )
        
        val mockData = SetTrailStatusMutation.Data(
            setTrailStatus = mockApolloTrail
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = SetTrailStatusMutation(mockId, com.example.genaitraining.type.TrailStatus.CLOSED),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockMutationCall = mockk<ApolloCall<SetTrailStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetTrailStatusMutation>()) } returns mockMutationCall
        coEvery { mockMutationCall.execute() } returns mockResponse

        val initialTrails = AllTrailsQuery.Data(allTrails = listOf(
            AllTrailsQuery.AllTrail("1", "Test", com.example.genaitraining.type.TrailStatus.OPEN, "Easy", true, false, false)
        ))
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery { mockQueryCall.execute() } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(initialTrails).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)
        repository.getTrails().first() // Load initial
        
        // When
        repository.updateTrailStatus(mockId, TrailStatus.CLOSED)
        val result = repository.getTrails().first()

        // Then
        assertEquals(TrailStatus.CLOSED, result[0].status)
    }

    @Test
    fun `getTrails should only load and subscribe once after initialization`() = runTest {
        val initialTrails = AllTrailsQuery.Data(
            allTrails = listOf(
                AllTrailsQuery.AllTrail("1", "Test", com.example.genaitraining.type.TrailStatus.OPEN, "Easy", true, false, false)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(initialTrails).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)

        repository.getTrails().first()
        repository.getTrails().first()

        coVerify(exactly = 1) { mockQueryCall.execute() }
    }

    @Test
    fun `getTrails should emit empty list when response data is null`() = runTest {
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)

        assertEquals(emptyList<com.example.genaitraining.domain.model.Trail>(), repository.getTrails().first())
    }

    @Test
    fun `getTrails should map null id and status to defaults`() = runTest {
        val mockData = AllTrailsQuery.Data(
            allTrails = listOf(
                AllTrailsQuery.AllTrail(null, "No Id Trail", null, "Easy", true, false, false)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(mockData).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)
        val result = repository.getTrails().first()[0]

        assertEquals("", result.id)
        assertEquals(TrailStatus.CLOSED, result.status)
    }

    @Test
    fun `updateTrailStatus with open should update target trail and preserve others`() = runTest {
        val initialTrails = AllTrailsQuery.Data(
            allTrails = listOf(
                AllTrailsQuery.AllTrail("1", "Trail One", com.example.genaitraining.type.TrailStatus.CLOSED, "Easy", true, false, false),
                AllTrailsQuery.AllTrail("2", "Trail Two", com.example.genaitraining.type.TrailStatus.OPEN, "Hard", false, true, true)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(initialTrails).build()

        val mutationData = SetTrailStatusMutation.Data(
            setTrailStatus = SetTrailStatusMutation.SetTrailStatus(
                id = "1",
                name = "Trail One",
                status = com.example.genaitraining.type.TrailStatus.OPEN
            )
        )
        val mockMutationCall = mockk<ApolloCall<SetTrailStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetTrailStatusMutation>()) } returns mockMutationCall
        coEvery {
            mockMutationCall.execute()
        } returns ApolloResponse.Builder(
            SetTrailStatusMutation("1", com.example.genaitraining.type.TrailStatus.OPEN),
            UUID.randomUUID()
        ).data(mutationData).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)
        repository.getTrails().first()

        repository.updateTrailStatus("1", TrailStatus.OPEN)
        val result = repository.getTrails().first()

        assertEquals(TrailStatus.OPEN, result.first { it.id == "1" }.status)
        assertEquals(TrailStatus.OPEN, result.first { it.id == "2" }.status)
    }

    @Test
    fun `updateTrailStatus with null response data should keep local state`() = runTest {
        val initialTrails = AllTrailsQuery.Data(
            allTrails = listOf(
                AllTrailsQuery.AllTrail("1", "Trail One", com.example.genaitraining.type.TrailStatus.OPEN, "Easy", true, false, false)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(initialTrails).build()

        val mockMutationCall = mockk<ApolloCall<SetTrailStatusMutation.Data>>()
        every { apolloClient.mutation(any<SetTrailStatusMutation>()) } returns mockMutationCall
        coEvery {
            mockMutationCall.execute()
        } returns ApolloResponse.Builder(
            SetTrailStatusMutation("1", com.example.genaitraining.type.TrailStatus.CLOSED),
            UUID.randomUUID()
        ).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf()

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)
        repository.getTrails().first()

        repository.updateTrailStatus("1", TrailStatus.CLOSED)

        assertEquals(TrailStatus.OPEN, repository.getTrails().first()[0].status)
    }

    @Test
    fun `subscription update with null status should default to closed`() = runTest {
        val initialTrails = AllTrailsQuery.Data(
            allTrails = listOf(
                AllTrailsQuery.AllTrail("1", "Trail One", com.example.genaitraining.type.TrailStatus.OPEN, "Easy", true, false, false)
            )
        )
        val mockQueryCall = mockk<ApolloCall<AllTrailsQuery.Data>>()
        every { apolloClient.query(any<AllTrailsQuery>()) } returns mockQueryCall
        coEvery {
            mockQueryCall.execute()
        } returns ApolloResponse.Builder(AllTrailsQuery(), UUID.randomUUID()).data(initialTrails).build()

        val mockSubResponse = ApolloResponse.Builder(
            operation = TrailStatusChangedSubscription(),
            requestUuid = UUID.randomUUID()
        ).data(
            TrailStatusChangedSubscription.Data(
                trailStatusChange = TrailStatusChangedSubscription.TrailStatusChange(
                    id = "1",
                    name = "Trail One",
                    status = null
                )
            )
        ).build()

        val mockSubCall = mockk<ApolloCall<TrailStatusChangedSubscription.Data>>()
        every { apolloClient.subscription(any<TrailStatusChangedSubscription>()) } returns mockSubCall
        every { mockSubCall.toFlow() } returns flowOf(mockSubResponse)

        val repository = TrailRepositoryImpl(apolloClient, testDispatcher)

        assertEquals(TrailStatus.CLOSED, repository.getTrails().first()[0].status)
    }
}
