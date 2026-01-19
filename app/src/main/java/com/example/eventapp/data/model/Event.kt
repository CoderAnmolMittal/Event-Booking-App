package com.example.eventapp.data.model

import com.google.firebase.Timestamp

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val capacity: Int = 0,
    val registeredCount: Int = 0,
    val date: Timestamp? = null,
    val createdBy: String = ""
)
