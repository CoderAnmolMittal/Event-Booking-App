package com.example.eventapp.ui.admin.add

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventapp.data.repository.EventRepository
import com.example.eventapp.ui.state.UiState
import com.google.firebase.Timestamp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AddEventViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    fun createEvent(
        title: String,
        description: String,
        date: Timestamp,
        capacity: Int,
        imageUri: Uri,
        adminId: String
    ) {
        _state.value = UiState.Loading
        viewModelScope.launch {
            runCatching {
                eventRepository.createEvent(title, description, date, capacity, imageUri, adminId)
            }.onSuccess { _state.value = UiState.Success(Unit) }
                .onFailure { _state.value = UiState.Error(it.message ?: "Failed to add event") }
        }
    }
}
