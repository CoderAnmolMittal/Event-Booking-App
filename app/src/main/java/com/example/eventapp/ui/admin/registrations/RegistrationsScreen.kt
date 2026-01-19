package com.example.eventapp.ui.admin.registrations

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.eventapp.data.model.Registration
import com.example.eventapp.ui.state.UiState

@Composable
fun RegistrationsScreen(
    viewModel: RegistrationsViewModel,
    eventId: String
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(eventId) { viewModel.load(eventId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Registrations", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))
        when (val s = state) {
            UiState.Loading -> Text("Loading...")
            is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                LazyColumn {
                    items(s.data) { reg ->
                        RegistrationRow(reg)
                    }
                }
            }
            UiState.Idle -> Unit
        }
    }
}

@Composable
private fun RegistrationRow(registration: Registration) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(registration.email, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Scanned: ${registration.scanned}")
            Text("QR: ${registration.qrToken.take(8)}...")
        }
    }
}
