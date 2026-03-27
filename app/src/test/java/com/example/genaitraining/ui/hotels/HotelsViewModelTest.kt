package com.example.genaitraining.ui.hotels

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.repository.HotelRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HotelsViewModelTest {

    private val repository: HotelRepository = mockk()
    private lateinit var viewModel: HotelsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HotelsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `LoadHotels intent should update state with hotels from repository`() = runTest {
        val mockHotels = listOf(
            Hotel("1", "Grand Mountain Lodge", 250, true, true, 450, true)
        )
        every { repository.getHotels() } returns flowOf(mockHotels)

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        assertEquals(mockHotels, viewModel.state.value.hotels)
        assertEquals(false, viewModel.state.value.isLoading)
    }
}
