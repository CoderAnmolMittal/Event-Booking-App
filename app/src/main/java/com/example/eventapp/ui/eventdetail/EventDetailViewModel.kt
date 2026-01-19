package com.example.eventapp.ui.eventdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventapp.data.model.Event
import com.example.eventapp.data.model.Registration
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.repository.EventRepository
import com.example.eventapp.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class EventDetailViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _eventState = MutableStateFlow<UiState<Event>>(UiState.Loading)
    val eventState: StateFlow<UiState<Event>> = _eventState

    private val _registrationState = MutableStateFlow<Registration?>(null)
    val registrationState: StateFlow<Registration?> = _registrationState

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun load(eventId: String, userId: String?) {
        viewModelScope.launch {
            runCatching { eventRepository.getEvent(eventId) }
                .onSuccess { event ->
                    if (event != null) _eventState.value = UiState.Success(event)
                    else _eventState.value = UiState.Error("Event not found")
                }
                .onFailure { _eventState.value = UiState.Error(it.message ?: "Unable to load") }

            if (userId != null) {
                runCatching { eventRepository.registrationForUser(eventId, userId) }
                    .onSuccess { _registrationState.value = it }
            }
        }
    }

    fun register(eventId: String, user: UserProfile) {
        _error.value = null
        viewModelScope.launch {
            runCatching { eventRepository.register(eventId, user) }
                .onSuccess { registration -> _registrationState.value = registration }
                .onFailure { ex -> _error.value = ex.message ?: "Unable to register" }
        }
    }
}
