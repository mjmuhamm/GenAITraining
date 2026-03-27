package com.example.genaitraining.ui.main

import org.junit.Assert.assertEquals
import org.junit.Test

class MainViewModelTest {

    private val viewModel = MainViewModel()

    @Test
    fun `initial state should default to lifts screen`() {
        assertEquals(Screen.Lifts, viewModel.state.value.selectedScreen)
        assertEquals(listOf(Screen.Lifts, Screen.Trails, Screen.Hotels), viewModel.state.value.screens)
    }

    @Test
    fun `select screen intent should update selected screen`() {
        viewModel.handleIntent(MainIntent.SelectScreen(Screen.Hotels))

        assertEquals(Screen.Hotels, viewModel.state.value.selectedScreen)
    }
}
