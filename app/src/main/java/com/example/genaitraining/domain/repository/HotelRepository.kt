package com.example.genaitraining.domain.repository

import com.example.genaitraining.domain.model.Hotel
import kotlinx.coroutines.flow.Flow

interface HotelRepository {
    fun getHotels(): Flow<List<Hotel>>
}
