package com.example.eventapp.ui.ticket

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
class TicketViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Registration>>(UiState.Loading)
    val state: StateFlow<UiState<Registration>> = _state

    fun load(eventId: String, userId: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            runCatching { eventRepository.registrationForUser(eventId, userId) }
                .onSuccess { registration ->
                    if (registration != null) _state.value = UiState.Success(registration)
                    else _state.value = UiState.Error("No ticket found")
                }
                .onFailure { _state.value = UiState.Error(it.message ?: "Unable to load ticket") }
        }
    }
}
