package com.example.eventapp.ui.auth

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.util.Log
import com.example.eventapp.auth.GoogleAuthUiClient
import com.example.eventapp.ui.state.UiState
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.common.api.ApiException

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    googleAuthUiClient: GoogleAuthUiClient,
    onSignedIn: (com.example.eventapp.data.model.UserProfile) -> Unit
) {
    val state by viewModel.authState.collectAsState()
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.data == null) {
            Log.e("AuthScreen", "Google Sign-In result data is null")
            return@rememberLauncherForActivityResult
        }
        
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        task.addOnSuccessListener { account ->
            val idToken = account.idToken
            Log.d("AuthScreen", "Got Google account, idToken is null: ${idToken == null}")
            if (idToken != null && idToken.isNotBlank()) {
                viewModel.signInWithGoogle(idToken)
            } else {
                // ID token is null or empty - this usually means the web client ID is incorrect
                Log.e("AuthScreen", "ID token is null or empty. Check web client ID configuration.")
                viewModel.signInWithGoogle("")
            }
        }.addOnFailureListener { exception ->
            val apiException = exception as? ApiException
            val statusCode = apiException?.statusCode
            Log.e("AuthScreen", "Google Sign-In failed: ${exception.message}, statusCode: $statusCode")
            
            // Status codes: 10 = SIGN_IN_CANCELLED, 12500 = STATUS_INTERNAL_ERROR (user cancelled)
            // Only show error if it's not a user cancellation
            if (statusCode != 10 && statusCode != 12500) {
                viewModel.signInWithGoogle("")
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.bootstrapExistingSession()
    }

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            val profile = (state as UiState.Success).data
            Log.d("AuthScreen", "Sign-in successful, calling onSignedIn with profile: ${profile.email}")
            onSignedIn(profile)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Event Registration",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Sign in with Google to continue",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = { launcher.launch(googleAuthUiClient.signInClient.signInIntent) }
        ) {
            Text("Continue with Google")
        }
        if (state is UiState.Loading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }
        if (state is UiState.Error) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Error: ${(state as UiState.Error).message}",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
