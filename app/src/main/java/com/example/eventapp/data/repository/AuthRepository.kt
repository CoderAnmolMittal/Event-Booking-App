package com.example.eventapp.data.repository

import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.remote.FirebaseService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val firebaseService: FirebaseService
) {
    suspend fun signInWithGoogle(idToken: String): UserProfile =
        firebaseService.signInWithGoogle(idToken)

    suspend fun getExistingProfile(): UserProfile? {
        val uid = firebaseService.currentUserId() ?: return null
        val email = firebaseService.currentUserEmail().orEmpty()
        return firebaseService.ensureUserProfile(uid, email = email)
    }

    fun currentUserId(): String? = firebaseService.currentUserId()
}
