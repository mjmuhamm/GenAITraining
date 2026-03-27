package com.example.genaitraining.domain.usecase

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.HotelRepository
import com.example.genaitraining.domain.repository.LiftRepository
import com.example.genaitraining.domain.repository.TrailRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UseCaseTest {

    private val hotelRepository: HotelRepository = mockk()
    private val liftRepository: LiftRepository = mockk()
    private val trailRepository: TrailRepository = mockk()

    @Test
    fun `GetHotelsUseCase should delegate to repository`() = runTest {
        val hotels = listOf(Hotel("1", "Lodge", 100, true, false, 200, true))
        every { hotelRepository.getHotels() } returns flowOf(hotels)

        val result = GetHotelsUseCase(hotelRepository).invoke().first()

        assertEquals(hotels, result)
    }

    @Test
    fun `GetLiftsUseCase should delegate to repository`() = runTest {
        val lifts = listOf(Lift("1", "Astra", LiftStatus.OPEN, 4, false, 100))
        every { liftRepository.getLifts() } returns flowOf(lifts)

        val result = GetLiftsUseCase(liftRepository).invoke().first()

        assertEquals(lifts, result)
    }

    @Test
    fun `UpdateLiftStatusUseCase should delegate to repository`() = runTest {
        coEvery { liftRepository.updateLiftStatus("1", LiftStatus.CLOSED) } returns Unit

        UpdateLiftStatusUseCase(liftRepository)("1", LiftStatus.CLOSED)

        coVerify(exactly = 1) { liftRepository.updateLiftStatus("1", LiftStatus.CLOSED) }
    }

    @Test
    fun `GetTrailsUseCase should delegate to repository`() = runTest {
        val trails = listOf(Trail("1", "Blue Bird", TrailStatus.OPEN, "Intermediate", true, false, false))
        every { trailRepository.getTrails() } returns flowOf(trails)

        val result = GetTrailsUseCase(trailRepository).invoke().first()

        assertEquals(trails, result)
    }

    @Test
    fun `UpdateTrailStatusUseCase should delegate to repository`() = runTest {
        coEvery { trailRepository.updateTrailStatus("1", TrailStatus.CLOSED) } returns Unit

        UpdateTrailStatusUseCase(trailRepository)("1", TrailStatus.CLOSED)

        coVerify(exactly = 1) { trailRepository.updateTrailStatus("1", TrailStatus.CLOSED) }
    }
}
