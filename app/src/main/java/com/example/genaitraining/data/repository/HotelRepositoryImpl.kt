package com.example.genaitraining.data.repository

import com.apollographql.apollo.ApolloClient
import com.example.genaitraining.AllHotelsQuery
import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.repository.HotelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HotelRepositoryImpl @Inject constructor(
    private val apolloClient: ApolloClient
) : HotelRepository {

    override fun getHotels(): Flow<List<Hotel>> = flow {
        val response = apolloClient.query(AllHotelsQuery()).execute()
        val hotels = response.data?.allHotels?.map { it.toDomain() } ?: emptyList()
        emit(hotels)
    }

    private fun AllHotelsQuery.AllHotel.toDomain() = Hotel(
        id = id,
        name = name,
        capacity = capacity,
        pool = pool,
        spa = spa,
        avgCost = avgCost,
        skiIn = skiIn ?: false
    )
}
