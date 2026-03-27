package com.example.genaitraining.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.genaitraining.ui.hotels.HotelsScreen
import com.example.genaitraining.ui.lifts.LiftsScreen
import com.example.genaitraining.ui.trails.TrailsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Lifts : Screen("lifts", "Lifts", Icons.Default.Home)
    object Trails : Screen("trails", "Trails", Icons.Default.List)
    object Hotels : Screen("hotels", "Hotels", Icons.Default.Place)
}

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        bottomBar = {
            NavigationBar {
                state.screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = state.selectedScreen == screen,
                        onClick = { viewModel.handleIntent(MainIntent.SelectScreen(screen)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (state.selectedScreen) {
                is Screen.Lifts -> LiftsScreen()
                is Screen.Trails -> TrailsScreen()
                is Screen.Hotels -> HotelsScreen()
            }
        }
    }
}
