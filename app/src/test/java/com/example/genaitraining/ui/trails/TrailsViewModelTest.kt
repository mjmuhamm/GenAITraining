package com.example.genaitraining.ui.trails

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.usecase.GetTrailsUseCase
import com.example.genaitraining.domain.usecase.UpdateTrailStatusUseCase
import io.mockk.coEvery
import io.mockk.coVerify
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
class TrailsViewModelTest {

    private val getTrailsUseCase: GetTrailsUseCase = mockk()
    private val updateTrailStatusUseCase: UpdateTrailStatusUseCase = mockk()
    private lateinit var viewModel: TrailsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TrailsViewModel(getTrailsUseCase, updateTrailStatusUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `LoadTrails intent should update state with trails from repository`() = runTest {
        val mockTrails = listOf(
            Trail("1", "Blue Bird", TrailStatus.OPEN, "Intermediate", true, false, false)
        )
        every { getTrailsUseCase() } returns flowOf(mockTrails)

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        assertEquals(mockTrails, viewModel.state.value.trails)
        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(null, viewModel.state.value.error)
    }

    @Test
    fun `LoadTrails failure should update state with error`() = runTest {
        val errorMessage = "Network Error"
        every { getTrailsUseCase() } returns flow {
            throw Exception(errorMessage)
        }

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `UpdateTrailStatus intent should call repository update`() = runTest {
        val id = "1"
        val status = TrailStatus.CLOSED
        coEvery { updateTrailStatusUseCase(id, status) } returns Unit

        viewModel.handleIntent(TrailsIntent.UpdateTrailStatus(id, status))
        advanceUntilIdle()

        coVerify { updateTrailStatusUseCase(id, status) }
    }

    @Test
    fun `UpdateTrailStatus failure should emit error effect`() = runTest {
        val id = "1"
        val status = TrailStatus.CLOSED
        val errorMessage = "Mutation Failed"
        coEvery { updateTrailStatusUseCase(id, status) } throws Exception(errorMessage)

        var receivedEffect: TrailsEffect? = null
        val job = launch {
            viewModel.effect.collect { receivedEffect = it }
        }

        viewModel.handleIntent(TrailsIntent.UpdateTrailStatus(id, status))
        advanceUntilIdle()

        assertNotNull(receivedEffect)
        assertEquals("Failed to update status: $errorMessage", (receivedEffect as TrailsEffect.ShowError).message)
        job.cancel()
    }

    @Test
    fun `LoadTrails failure with null message should emit unknown error effect`() = runTest {
        every { getTrailsUseCase() } returns flow {
            throw Exception()
        }

        var receivedEffect: TrailsEffect? = null
        val job = launch {
            viewModel.effect.collect { receivedEffect = it }
        }

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        assertEquals(null, viewModel.state.value.error)
        assertEquals("Unknown error", (receivedEffect as TrailsEffect.ShowError).message)
        job.cancel()
    }

    @Test
    fun `LoadTrails should not start a second observer while one is active`() = runTest {
        val trailsFlow = MutableSharedFlow<List<Trail>>(replay = 1)
        trailsFlow.tryEmit(listOf(Trail("1", "Blue Bird", TrailStatus.OPEN, "Intermediate", true, false, false)))
        every { getTrailsUseCase() } returns trailsFlow

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        verify(exactly = 1) { getTrailsUseCase() }
    }
}
