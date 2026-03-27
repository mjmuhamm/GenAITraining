package com.example.genaitraining.ui.hotels

import com.example.genaitraining.domain.model.Hotel
import com.example.genaitraining.domain.usecase.GetHotelsUseCase
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HotelsViewModelTest {

    private val getHotelsUseCase: GetHotelsUseCase = mockk()
    private lateinit var viewModel: HotelsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = HotelsViewModel(getHotelsUseCase)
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
        every { getHotelsUseCase() } returns flowOf(mockHotels)

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        assertEquals(mockHotels, viewModel.state.value.hotels)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `LoadHotels failure should update state with error`() = runTest {
        val errorMessage = "Network Error"
        every { getHotelsUseCase() } returns flow {
            throw Exception(errorMessage)
        }

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `LoadHotels failure with null message should emit unknown error effect`() = runTest {
        every { getHotelsUseCase() } returns flow {
            throw Exception()
        }

        var receivedEffect: HotelsEffect? = null
        val job = launch {
            viewModel.effect.collect { receivedEffect = it }
        }

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        assertNotNull(receivedEffect)
        assertEquals("Unknown error", (receivedEffect as HotelsEffect.ShowError).message)
        job.cancel()
    }

    @Test
    fun `LoadHotels should not start a second observer while one is active`() = runTest {
        val hotelsFlow = MutableSharedFlow<List<Hotel>>(replay = 1)
        hotelsFlow.tryEmit(listOf(Hotel("1", "Grand Mountain Lodge", 250, true, true, 450, true)))
        every { getHotelsUseCase() } returns hotelsFlow

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        viewModel.handleIntent(HotelsIntent.LoadHotels)
        advanceUntilIdle()

        verify(exactly = 1) { getHotelsUseCase() }
    }
}
