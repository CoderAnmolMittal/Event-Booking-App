package com.example.eventapp.ui.admin.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventapp.data.model.Registration
import com.example.eventapp.data.repository.EventRepository
import com.example.eventapp.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Registration>>(UiState.Idle)
    val state: StateFlow<UiState<Registration>> = _state

    fun validate(content: String) {
        val parts = content.split("|")
        if (parts.size < 2) {
            _state.value = UiState.Error("Invalid QR content")
            return
        }
        val eventId = parts[0]
        val token = parts[1]

        _state.value = UiState.Loading
        viewModelScope.launch {
            runCatching {
                val reg = eventRepository.registrationByToken(token)
                    ?: throw IllegalStateException("Registration not found")
                if (reg.eventId != eventId) throw IllegalStateException("Event mismatch")
                if (reg.scanned) throw IllegalStateException("Ticket already scanned")
                eventRepository.markScanned(reg.id)
            }.onSuccess { updated -> _state.value = UiState.Success(updated) }
                .onFailure { ex -> _state.value = UiState.Error(ex.message ?: "Scan failed") }
        }
    }

    fun reset() {
        _state.value = UiState.Idle
    }
}
