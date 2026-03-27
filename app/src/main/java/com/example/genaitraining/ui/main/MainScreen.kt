package com.example.genaitraining.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun MainScreen() {
    var selectedScreen by remember { mutableStateOf<Screen>(Screen.Lifts) }
    val screens = listOf(Screen.Lifts, Screen.Trails, Screen.Hotels)

    Scaffold(
        bottomBar = {
            NavigationBar {
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selectedScreen == screen,
                        onClick = { selectedScreen = screen }
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(modifier = Modifier.padding(innerPadding)) {
            when (selectedScreen) {
                is Screen.Lifts -> LiftsScreen(hiltViewModel())
                is Screen.Trails -> TrailsScreen(hiltViewModel())
                is Screen.Hotels -> HotelsScreen(hiltViewModel())
            }
        }
    }
}
