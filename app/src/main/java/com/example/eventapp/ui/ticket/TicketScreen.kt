package com.example.eventapp.ui.ticket

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.eventapp.ui.state.UiState
import com.example.eventapp.utils.QrGenerator

@Composable
fun TicketScreen(
    viewModel: TicketViewModel,
    eventId: String,
    userId: String
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(eventId, userId) { viewModel.load(eventId, userId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val s = state) {
            UiState.Loading -> Text("Loading ticket...")
            is UiState.Error -> Text(s.message, color = MaterialTheme.colorScheme.error)
            is UiState.Success -> {
                val content = "${s.data.eventId}|${s.data.qrToken}"
                Text("Your Ticket", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(12.dp))
                Image(
                    bitmap = QrGenerator.generate(content).asImageBitmap(),
                    contentDescription = "QR Ticket",
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Show this QR at entry. Valid for single scan.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            UiState.Idle -> Unit
        }
    }
}
