package com.example.eventapp.ui.eventdetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.eventapp.data.model.Event
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.ui.state.UiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun EventDetailScreen(
    viewModel: EventDetailViewModel,
    eventId: String,
    currentUser: UserProfile,
    onViewTicket: (String) -> Unit
) {
    val eventState by viewModel.eventState.collectAsState()
    val registration by viewModel.registrationState.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(eventId) { viewModel.load(eventId, currentUser.uid) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (val state = eventState) {
            UiState.Loading -> Text("Loading event...")
            is UiState.Error -> Text(
                text = state.message,
                color = MaterialTheme.colorScheme.error
            )
            is UiState.Success -> {
                EventDetailContent(
                    event = state.data,
                    isRegistered = registration != null,
                    onRegister = { viewModel.register(eventId, currentUser) },
                    onViewTicket = { onViewTicket(eventId) }
                )
            }
            UiState.Idle -> Unit
        }
        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error!!,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun EventDetailContent(
    event: Event,
    isRegistered: Boolean,
    onRegister: () -> Unit,
    onViewTicket: () -> Unit
) {
    if (event.imageUrl.isNotEmpty()) {
        Image(
            painter = rememberAsyncImagePainter(event.imageUrl),
            contentDescription = event.title,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
    Text(event.title, style = MaterialTheme.typography.headlineSmall)
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())
            .format(event.date?.toDate() ?: java.util.Date()),
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = event.description, style = MaterialTheme.typography.bodyMedium)
    Spacer(modifier = Modifier.height(12.dp))
    Text(
        text = "Capacity: ${event.registeredCount}/${event.capacity}",
        style = MaterialTheme.typography.bodySmall
    )
    Spacer(modifier = Modifier.height(16.dp))
    if (isRegistered) {
        Button(onClick = onViewTicket, modifier = Modifier.fillMaxWidth()) {
            Text("View Ticket")
        }
    } else {
        val isFull = event.registeredCount >= event.capacity
        Button(
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isFull
        ) {
            Text(if (isFull) "Sold Out" else "Register Now")
        }
    }
}
