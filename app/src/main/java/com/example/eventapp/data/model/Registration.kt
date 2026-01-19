package com.example.eventapp.data.model

import com.google.firebase.Timestamp

data class Registration(
    val id: String = "",
    val eventId: String = "",
    val userId: String = "",
    val email: String = "",
    val qrToken: String = "",
    val scanned: Boolean = false,
    val createdAt: Timestamp? = null
)
