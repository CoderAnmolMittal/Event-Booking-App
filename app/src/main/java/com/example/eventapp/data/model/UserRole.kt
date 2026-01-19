package com.example.eventapp.data.model

enum class UserRole {
    USER,
    ADMIN;

    companion object {
        fun fromString(raw: String?): UserRole = when (raw?.lowercase()) {
            "admin" -> ADMIN
            else -> USER
        }
    }
}
