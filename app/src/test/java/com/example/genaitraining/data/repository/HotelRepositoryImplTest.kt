package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloCall
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.example.genaitraining.AllHotelsQuery
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class HotelRepositoryImplTest {

    private val apolloClient: ApolloClient = mockk()

    @Test
    fun `getHotels should fetch from apollo and emit list`() = runTest {
        // Given
        val mockApolloHotel = AllHotelsQuery.AllHotel(
            id = "1",
            name = "Test Hotel",
            capacity = 100,
            pool = true,
            spa = true,
            avgCost = 200,
            skiIn = true
        )
        
        val mockData = AllHotelsQuery.Data(
            allHotels = listOf(mockApolloHotel)
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = AllHotelsQuery(),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockCall = mockk<ApolloCall<AllHotelsQuery.Data>>()
        every { apolloClient.query(any<AllHotelsQuery>()) } returns mockCall
        coEvery { mockCall.execute() } returns mockResponse

        // When
        val repository = HotelRepositoryImpl(apolloClient)
        val result = repository.getHotels().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("Test Hotel", result[0].name)
        assertEquals(true, result[0].pool)
        assertEquals(true, result[0].skiIn)
    }

    @Test
    fun `getHotels with null skiIn should default to false`() = runTest {
        // Given
        val mockApolloHotel = AllHotelsQuery.AllHotel(
            id = "1",
            name = "Test Hotel",
            capacity = 100,
            pool = true,
            spa = true,
            avgCost = 200,
            skiIn = null
        )
        
        val mockData = AllHotelsQuery.Data(
            allHotels = listOf(mockApolloHotel)
        )
        
        val mockResponse = ApolloResponse.Builder(
            operation = AllHotelsQuery(),
            requestUuid = UUID.randomUUID()
        ).data(mockData).build()

        val mockCall = mockk<ApolloCall<AllHotelsQuery.Data>>()
        every { apolloClient.query(any<AllHotelsQuery>()) } returns mockCall
        coEvery { mockCall.execute() } returns mockResponse

        // When
        val repository = HotelRepositoryImpl(apolloClient)
        val result = repository.getHotels().first()

        // Then
        assertEquals(false, result[0].skiIn)
    }

    @Test
    fun `getHotels with null response data should emit empty list`() = runTest {
        val mockCall = mockk<ApolloCall<AllHotelsQuery.Data>>()
        every { apolloClient.query(any<AllHotelsQuery>()) } returns mockCall
        coEvery { mockCall.execute() } returns ApolloResponse.Builder(
            operation = AllHotelsQuery(),
            requestUuid = UUID.randomUUID()
        ).build()

        val repository = HotelRepositoryImpl(apolloClient)
        val result = repository.getHotels().first()

        assertEquals(emptyList<AllHotelsQuery.AllHotel>().size, result.size)
    }

}
