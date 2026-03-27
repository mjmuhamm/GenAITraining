package com.example.genaitraining.ui.lifts

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

/**
 * Espresso: Standard UI testing framework for Android.
 * Compose UI Test: Extension of Espresso for Jetpack Compose.
 * JUnit: Standard testing framework.
 * Mockk-Android: Mockk version optimized for on-device/instrumented tests.
 */
class LiftsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule() // Compose UI Test implementation

    private val viewModel: LiftsViewModel = mockk(relaxed = true) // Mockk-Android implementation

    @Test
    fun liftsScreen_displaysLifts() {
        // Given (Mockk)
        val mockLifts = listOf(
            Lift("1", "Powder Pass", LiftStatus.OPEN, 6, true, 1200)
        )
        val stateFlow = MutableStateFlow(LiftsState(lifts = mockLifts))
        every { viewModel.state } returns stateFlow

        // When (Compose UI Test)
        composeTestRule.setContent {
            LiftsScreen(viewModel = viewModel)
        }

        // Then (Espresso/Compose Assertions)
        composeTestRule.onNodeWithText("Powder Pass").assertIsDisplayed()
        composeTestRule.onNodeWithText("Capacity: 6 | Night: Yes").assertIsDisplayed()
    }

    @Test
    fun clickingRefresh_triggersLoadIntent() {
        // Given
        val stateFlow = MutableStateFlow(LiftsState())
        val effectFlow = MutableSharedFlow<LiftsEffect>()
        every { viewModel.state } returns stateFlow
        every { viewModel.effect } returns effectFlow

        // When
        composeTestRule.setContent {
            LiftsScreen(viewModel = viewModel)
        }
        
        // Find the refresh button by its content description and click
        composeTestRule.onNodeWithContentDescription("Refresh").performClick() // Espresso/Compose Interaction

        // Then (Mockk Verify)
        verify { viewModel.handleIntent(LiftsIntent.LoadLifts) }
    }
}
