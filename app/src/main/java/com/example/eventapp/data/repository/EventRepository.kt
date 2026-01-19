package com.example.eventapp.data.repository

import android.net.Uri
import com.example.eventapp.data.model.Event
import com.example.eventapp.data.model.Registration
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.remote.FirebaseService
import com.google.firebase.Timestamp
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepository @Inject constructor(
    private val firebaseService: FirebaseService
) {
    suspend fun getEvents(): List<Event> = firebaseService.fetchEvents()

    suspend fun getEvent(eventId: String): Event? = firebaseService.getEvent(eventId)

    suspend fun register(eventId: String, user: UserProfile): Registration =
        firebaseService.registerForEvent(eventId, user)

    suspend fun registrationForUser(eventId: String, userId: String): Registration? =
        firebaseService.registrationForUser(eventId, userId)

    suspend fun createEvent(
        title: String,
        description: String,
        date: Timestamp,
        capacity: Int,
        imageUri: Uri,
        createdBy: String
    ): Event = firebaseService.createEvent(title, description, date, capacity, imageUri, createdBy)

    suspend fun registrationsForEvent(eventId: String): List<Registration> =
        firebaseService.registrationsForEvent(eventId)

    suspend fun registrationByToken(token: String): Registration? =
        firebaseService.registrationByToken(token)

    suspend fun markScanned(registrationId: String): Registration =
        firebaseService.markTicketScanned(registrationId)
}
