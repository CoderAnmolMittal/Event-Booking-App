package com.example.eventapp.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventapp.data.model.Event
import com.example.eventapp.data.repository.EventRepository
import com.example.eventapp.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _events = MutableStateFlow<UiState<List<Event>>>(UiState.Loading)
    val events: StateFlow<UiState<List<Event>>> = _events

    fun load() {
        _events.value = UiState.Loading
        viewModelScope.launch {
            runCatching { eventRepository.getEvents() }
                .onSuccess { _events.value = UiState.Success(it) }
                .onFailure { _events.value = UiState.Error(it.message ?: "Failed to load") }
        }
    }
}
