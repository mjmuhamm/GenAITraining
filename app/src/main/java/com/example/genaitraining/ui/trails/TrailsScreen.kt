package com.example.genaitraining.ui.trails

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.genaitraining.domain.model.Trail
import com.example.genaitraining.domain.model.TrailStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrailsScreen(viewModel: TrailsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(TrailsIntent.LoadTrails)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is TrailsEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Mountain Trails") },
                actions = {
                    IconButton(onClick = { viewModel.handleIntent(TrailsIntent.LoadTrails) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.trails, key = { it.id }) { trail ->
                    TrailItem(
                        trail = trail,
                        onStatusChange = { newStatus ->
                            viewModel.handleIntent(TrailsIntent.UpdateTrailStatus(trail.id, newStatus))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TrailItem(trail: Trail, onStatusChange: (TrailStatus) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = trail.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Difficulty: ${trail.difficulty} | Groomed: ${if (trail.groomed) "Yes" else "No"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            TrailStatusToggle(status = trail.status, onStatusChange = onStatusChange)
        }
    }
}

@Composable
fun TrailStatusToggle(status: TrailStatus, onStatusChange: (TrailStatus) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = when (status) {
                    TrailStatus.OPEN -> Color(0xFF4CAF50)
                    TrailStatus.CLOSED -> Color(0xFFF44336)
                }
            )
        ) {
            Text(status.name)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            TrailStatus.values().forEach { s ->
                DropdownMenuItem(
                    text = { Text(s.name) },
                    onClick = {
                        onStatusChange(s)
                        expanded = false
                    }
                )
            }
        }
    }
}
