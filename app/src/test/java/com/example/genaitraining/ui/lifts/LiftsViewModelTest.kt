package com.example.genaitraining.ui.lifts

import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import com.example.genaitraining.domain.repository.LiftRepository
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

/**
 * JUnit: Standard testing framework for Java/Kotlin.
 * Robolectric: Allows running Android-specific tests (like ViewModel or Context) on the JVM.
 * Mockk: Powerful mocking library for Kotlin.
 * kotlinx-coroutines-test: Essential for testing Coroutines/Flows.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class) // Robolectric implementation
class LiftsViewModelTest {

    private val repository: LiftRepository = mockk() // Mockk implementation
    private lateinit var viewModel: LiftsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher) // kotlinx-coroutines-test implementation
        viewModel = LiftsViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `LoadLifts intent should update state with lifts from repository`() = runTest { // kotlinx-coroutines-test
        // Given (Mockk)
        val mockLifts = listOf(
            Lift("1", "Astra Express", LiftStatus.OPEN, 4, false, 500)
        )
        every { repository.getLifts() } returns flowOf(mockLifts)

        // When
        viewModel.handleIntent(LiftsIntent.LoadLifts)
        advanceUntilIdle() // Ensure all coroutines finish

        // Then (JUnit)
        assertEquals(mockLifts, viewModel.state.value.lifts)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `UpdateLiftStatus intent should call repository update`() = runTest {
        // Given
        val id = "1"
        val status = LiftStatus.CLOSED
        coEvery { repository.updateLiftStatus(id, status) } returns Unit

        // When
        viewModel.handleIntent(LiftsIntent.UpdateLiftStatus(id, status))
        advanceUntilIdle()

        // Then (Mockk verify)
        coVerify { repository.updateLiftStatus(id, status) }
    }
}
