package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.repository.HotelRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHotelsUseCase @Inject constructor(
    private val hotelRepository: HotelRepository
) {
    operator fun invoke(): Flow<List<Hotel>> = hotelRepository.getHotels()
}
