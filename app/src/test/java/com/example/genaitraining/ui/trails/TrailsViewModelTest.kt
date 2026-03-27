package com.example.genaitraining.ui.trails

import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus
import com.example.genaitraining.domain.repository.TrailRepository
import io.mockk.coEvery
import io.mockk.coVerify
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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class) // Robolectric implementation
class TrailsViewModelTest {

    private val repository: TrailRepository = mockk() // Mockk implementation
    private lateinit var viewModel: TrailsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher) // kotlinx-coroutines-test implementation
        viewModel = TrailsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `LoadTrails intent should update state with trails from repository`() = runTest { // kotlinx-coroutines-test
        val mockTrails = listOf(
            Trail("1", "Blue Bird", TrailStatus.OPEN, "Intermediate", true, false, false)
        )
        every { repository.getTrails() } returns flowOf(mockTrails) // Mockk implementation

        viewModel.handleIntent(TrailsIntent.LoadTrails)
        advanceUntilIdle()

        assertEquals(mockTrails, viewModel.state.value.trails) // JUnit implementation
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `UpdateTrailStatus intent should call repository update`() = runTest {
        val id = "1"
        val status = TrailStatus.CLOSED
        coEvery { repository.updateTrailStatus(id, status) } returns Unit // Mockk implementation

        viewModel.handleIntent(TrailsIntent.UpdateTrailStatus(id, status))
        advanceUntilIdle()

        coVerify { repository.updateTrailStatus(id, status) } // Mockk implementation
    }
}
