package com.example.genaitraining.ui.lifts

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
import com.example.genaitraining.domain.model.Lift
import com.example.genaitraining.domain.model.LiftStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiftsScreen(viewModel: LiftsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.handleIntent(LiftsIntent.LoadLifts)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is LiftsEffect.ShowError -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Snowtooth Lifts") },
                actions = {
                    IconButton(onClick = { viewModel.handleIntent(LiftsIntent.LoadLifts) }) {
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
                items(state.lifts, key = { it.id }) { lift ->
                    LiftItem(
                        lift = lift,
                        onStatusChange = { newStatus ->
                            viewModel.handleIntent(LiftsIntent.UpdateLiftStatus(lift.id, newStatus))
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LiftItem(lift: Lift, onStatusChange: (LiftStatus) -> Unit) {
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
                Text(text = lift.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Capacity: ${lift.capacity} | Night: ${if (lift.night) "Yes" else "No"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            StatusToggle(status = lift.status, onStatusChange = onStatusChange)
        }
    }
}

@Composable
fun StatusToggle(status: LiftStatus, onStatusChange: (LiftStatus) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            onClick = { expanded = true },
            colors = ButtonDefaults.buttonColors(
                containerColor = when (status) {
                    LiftStatus.OPEN -> Color(0xFF4CAF50)
                    LiftStatus.CLOSED -> Color(0xFFF44336)
                    LiftStatus.HOLD -> Color(0xFFFFC107)
                }
            )
        ) {
            Text(status.name)
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            LiftStatus.values().forEach { s ->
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
