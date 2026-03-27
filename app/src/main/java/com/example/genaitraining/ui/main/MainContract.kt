package com.example.genaitraining.ui.main

data class MainState(
    val selectedScreen: Screen = Screen.Lifts,
    val screens: List<Screen> = listOf(Screen.Lifts, Screen.Trails, Screen.Hotels)
)

sealed class MainIntent {
    data class SelectScreen(val screen: Screen) : MainIntent()
}

sealed class MainEffect
