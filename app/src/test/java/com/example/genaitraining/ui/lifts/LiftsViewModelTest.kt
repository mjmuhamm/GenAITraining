package com.example.genaitraining.ui.lifts

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.usecase.GetLiftsUseCase
import com.example.genaitraining.domain.usecase.UpdateLiftStatusUseCase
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
class LiftsViewModelTest {

    private val getLiftsUseCase: GetLiftsUseCase = mockk()
    private val updateLiftStatusUseCase: UpdateLiftStatusUseCase = mockk()
    private lateinit var viewModel: LiftsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LiftsViewModel(getLiftsUseCase, updateLiftStatusUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `LoadLifts intent should update state with lifts from repository`() = runTest {
        val mockLifts = listOf(
            Lift("1", "Astra Express", LiftStatus.OPEN, 4, false, 500)
        )
        every { getLiftsUseCase() } returns flowOf(mockLifts)

        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle()

        assertEquals(mockLifts, viewModel.state.value.lifts)
        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(null, viewModel.state.value.error)
    }

    @Test
    fun `LoadLifts failure should update state with error`() = runTest {
        val errorMessage = "Network Error"
        every { getLiftsUseCase() } returns kotlinx.coroutines.flow.flow {
            throw Exception(errorMessage)
        }

        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle()

        assertEquals(false, viewModel.state.value.isLoading)
        assertEquals(errorMessage, viewModel.state.value.error)
    }

    @Test
    fun `UpdateLiftStatus intent should call repository update`() = runTest {
        val id = "1"
        val status = LiftStatus.CLOSED
        coEvery { updateLiftStatusUseCase(id, status) } returns Unit

        viewModel.handleIntent(LiftsIntent.UpdateLiftStatus(id, status))
        advanceUntilIdle()

        coVerify { updateLiftStatusUseCase(id, status) }
    }

    @Test
    fun `UpdateLiftStatus failure should emit error effect`() = runTest {
        val id = "1"
        val status = LiftStatus.CLOSED
        val errorMessage = "Mutation Failed"
        coEvery { updateLiftStatusUseCase(id, status) } throws Exception(errorMessage)

        var receivedEffect: LiftsEffect? = null
        val job = launch {
            viewModel.effect.collect { receivedEffect = it }
        }

        viewModel.handleIntent(LiftsIntent.UpdateLiftStatus(id, status))
        advanceUntilIdle()

        assertNotNull(receivedEffect)
        assertEquals("Failed to update status: $errorMessage", (receivedEffect as LiftsEffect.ShowError).message)
        job.cancel()
    }

    @Test
    fun `LoadLifts failure with null message should emit unknown error effect`() = runTest {
        every { getLiftsUseCase() } returns flow {
            throw Exception()
        }

        var receivedEffect: LiftsEffect? = null
        val job = launch {
            viewModel.effect.collect { receivedEffect = it }
        }

        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle()

        assertEquals(null, viewModel.state.value.error)
        assertEquals("Unknown error", (receivedEffect as LiftsEffect.ShowError).message)
        job.cancel()
    }

    @Test
    fun `LoadLifts should not start a second observer while one is active`() = runTest {
        val liftsFlow = MutableSharedFlow<List<Lift>>(replay = 1)
        liftsFlow.tryEmit(listOf(Lift("1", "Astra Express", LiftStatus.OPEN, 4, false, 500)))
        every { getLiftsUseCase() } returns liftsFlow

        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle()

        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle()

        verify(exactly = 1) { getLiftsUseCase() }
    }
}
