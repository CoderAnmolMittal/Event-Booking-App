package com.example.eventapp.data.remote

import android.net.Uri
import com.example.eventapp.data.model.Event
import com.example.eventapp.data.model.Registration
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.model.UserRole
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseService @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {

    private val usersCollection get() = firestore.collection("users")
    private val eventsCollection get() = firestore.collection("events")
    private val registrationsCollection get() = firestore.collection("registrations")

    suspend fun signInWithGoogle(idToken: String): UserProfile {
        android.util.Log.d("FirebaseService", "Starting Google sign-in with token (length: ${idToken.length})")
        try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            android.util.Log.d("FirebaseService", "Credential created, signing in with Firebase...")
            val result = auth.signInWithCredential(credential).await()
            val user = result.user
                ?: throw IllegalStateException("Google sign-in failed: user is null")
            android.util.Log.d("FirebaseService", "Firebase sign-in successful! UID: ${user.uid}, Email: ${user.email}")
            val profile = ensureUserProfile(user.uid, user.email ?: "")
            android.util.Log.d("FirebaseService", "User profile ensured: $profile")
            return profile
        } catch (e: Exception) {
            android.util.Log.e("FirebaseService", "Firebase sign-in error: ${e.message}", e)
            throw e
        }
    }

    suspend fun ensureUserProfile(uid: String, email: String): UserProfile {
        android.util.Log.d("FirebaseService", "Ensuring user profile for UID: $uid, Email: $email")
        android.util.Log.d("FirebaseService", "Current Firebase Auth UID: ${auth.currentUser?.uid}")
        
        try {
            // Verify user is authenticated
            val currentUid = auth.currentUser?.uid
            if (currentUid != uid) {
                throw IllegalStateException("Authenticated user UID ($currentUid) doesn't match requested UID ($uid)")
            }
            
            val doc = usersCollection.document(uid).get().await()
            android.util.Log.d("FirebaseService", "Document exists: ${doc.exists()}")
            
            val role = if (doc.exists()) {
                val existingRole = doc.getString("role")
                android.util.Log.d("FirebaseService", "Existing role: $existingRole")
                UserRole.fromString(existingRole)
            } else {
                android.util.Log.d("FirebaseService", "Creating new user document in Firestore...")
                val defaultRole = mapOf(
                    "email" to email,
                    "role" to "user"
                )
                try {
                    // Use set() instead of merge() for first-time creation to ensure it works
                    usersCollection.document(uid).set(defaultRole).await()
                    android.util.Log.d("FirebaseService", "User document created successfully in Firestore")
                } catch (writeError: Exception) {
                    android.util.Log.e("FirebaseService", "Failed to write user document: ${writeError.message}", writeError)
                    // If write fails due to permissions, try again with merge
                    try {
                        usersCollection.document(uid).set(defaultRole, SetOptions.merge()).await()
                        android.util.Log.d("FirebaseService", "User document created with merge option")
                    } catch (mergeError: Exception) {
                        android.util.Log.e("FirebaseService", "Failed to write user document even with merge: ${mergeError.message}", mergeError)
                        throw mergeError
                    }
                }
                UserRole.USER
            }
            val profile = UserProfile(uid = uid, email = email, role = role)
            android.util.Log.d("FirebaseService", "Returning profile: $profile")
            return profile
        } catch (e: Exception) {
            android.util.Log.e("FirebaseService", "Error ensuring user profile: ${e.message}", e)
            android.util.Log.e("FirebaseService", "Exception type: ${e.javaClass.simpleName}")
            throw e
        }
    }

    fun currentUserId(): String? = auth.currentUser?.uid
    fun currentUserEmail(): String? = auth.currentUser?.email

    suspend fun fetchEvents(): List<Event> {
        val snapshot = eventsCollection.orderBy("date").get().await()
        return snapshot.documents.mapNotNull { it.toEvent() }
    }

    suspend fun getEvent(eventId: String): Event? =
        eventsCollection.document(eventId).get().await().toEvent()

    suspend fun createEvent(
        title: String,
        description: String,
        date: Timestamp,
        capacity: Int,
        imageUri: Uri,
        createdBy: String
    ): Event {
        val imageUrl = uploadEventImage(imageUri, title)
        val doc = eventsCollection.document()
        val payload = mapOf(
            "id" to doc.id,
            "title" to title,
            "description" to description,
            "capacity" to capacity,
            "registeredCount" to 0,
            "date" to date,
            "imageUrl" to imageUrl,
            "createdBy" to createdBy
        )
        doc.set(payload).await()
        return doc.get().await().toEvent()
            ?: throw IllegalStateException("Unable to read created event")
    }

    private suspend fun uploadEventImage(uri: Uri, title: String): String {
        val path = "events/${UUID.randomUUID()}-${title.replace(" ", "_")}.jpg"
        val ref = storage.reference.child(path)
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun registerForEvent(eventId: String, user: UserProfile): Registration {
        val eventRef = eventsCollection.document(eventId)
        val registrationId = "${eventId}_${user.uid}"
        val regRef = registrationsCollection.document(registrationId)
        val token = UUID.randomUUID().toString()
        firestore.runTransaction { tx ->
            val eventSnap = tx.get(eventRef)
            if (!eventSnap.exists()) throw IllegalStateException("Event not found")
            val capacity = eventSnap.getLong("capacity")?.toInt() ?: 0
            val registeredCount = eventSnap.getLong("registeredCount")?.toInt() ?: 0
            if (registeredCount >= capacity) throw IllegalStateException("Capacity reached")
            if (tx.get(regRef).exists()) throw IllegalStateException("Already registered")

            val registration = mapOf(
                "id" to registrationId,
                "eventId" to eventId,
                "userId" to user.uid,
                "email" to user.email,
                "qrToken" to token,
                "scanned" to false,
                "createdAt" to Timestamp.now()
            )
            tx.set(regRef, registration)
            tx.update(eventRef, "registeredCount", registeredCount + 1)
        }.await()
        return regRef.get().await().toRegistration()
            ?: throw IllegalStateException("Registration missing after save")
    }

    suspend fun registrationForUser(eventId: String, userId: String): Registration? {
        return registrationsCollection.document("${eventId}_${userId}")
            .get().await().toRegistration()
    }

    suspend fun registrationsForEvent(eventId: String): List<Registration> {
        val snapshot = registrationsCollection
            .whereEqualTo("eventId", eventId)
            .get()
            .await()
        return snapshot.documents.mapNotNull { it.toRegistration() }
    }

    suspend fun registrationByToken(token: String): Registration? {
        val snapshot = registrationsCollection
            .whereEqualTo("qrToken", token)
            .limit(1)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.toRegistration()
    }

    suspend fun markTicketScanned(registrationId: String): Registration {
        val docRef = registrationsCollection.document(registrationId)
        firestore.runTransaction { tx ->
            val doc = tx.get(docRef)
            if (!doc.exists()) throw IllegalStateException("Registration missing")
            val scanned = doc.getBoolean("scanned") ?: false
            if (scanned) throw IllegalStateException("Ticket already scanned")
            tx.update(docRef, "scanned", true)
        }.await()
        return docRef.get().await().toRegistration()
            ?: throw IllegalStateException("Registration missing")
    }

    private fun DocumentSnapshot.toEvent(): Event? {
        val ts = getTimestamp("date")
        return Event(
            id = getString("id") ?: id,
            title = getString("title").orEmpty(),
            description = getString("description").orEmpty(),
            imageUrl = getString("imageUrl").orEmpty(),
            capacity = getLong("capacity")?.toInt() ?: 0,
            registeredCount = getLong("registeredCount")?.toInt() ?: 0,
            date = ts,
            createdBy = getString("createdBy").orEmpty()
        )
    }

    private fun DocumentSnapshot.toRegistration(): Registration? {
        return Registration(
            id = getString("id") ?: id,
            eventId = getString("eventId").orEmpty(),
            userId = getString("userId").orEmpty(),
            email = getString("email").orEmpty(),
            qrToken = getString("qrToken").orEmpty(),
            scanned = getBoolean("scanned") ?: false,
            createdAt = getTimestamp("createdAt")
        )
    }
}
