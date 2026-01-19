package com.example.eventapp.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventapp.data.model.Event
import com.example.eventapp.ui.state.UiState

@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel,
    onAddEvent: () -> Unit,
    onRegistrations: (String) -> Unit,
    onScan: () -> Unit
) {
    val state by viewModel.events.collectAsState()
    LaunchedEffect(Unit) { viewModel.load() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Admin Dashboard", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddEvent, modifier = Modifier.weight(1f)) { Text("Add Event") }
            Button(onClick = onScan, modifier = Modifier.weight(1f)) { Text("Scan Ticket") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            UiState.Loading -> Text("Loading events...")
            is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(s.data) { event ->
                    EventManageCard(event = event, onRegistrations = onRegistrations)
                }
            }
            UiState.Idle -> Unit
        }
    }
}

@Composable
private fun EventManageCard(event: Event, onRegistrations: (String) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(event.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Registered: ${event.registeredCount}/${event.capacity}")
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { onRegistrations(event.id) }) { Text("View Registrations") }
        }
    }
}
