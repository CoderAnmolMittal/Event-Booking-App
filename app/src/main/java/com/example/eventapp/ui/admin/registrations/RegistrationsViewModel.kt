package com.example.eventapp.ui.admin.registrations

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
class RegistrationsViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Registration>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Registration>>> = _state

    fun load(eventId: String) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            runCatching { eventRepository.registrationsForEvent(eventId) }
                .onSuccess { _state.value = UiState.Success(it) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Failed to load") }
        }
    }
}
