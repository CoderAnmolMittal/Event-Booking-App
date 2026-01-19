




package com.example.eventapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.eventapp.auth.GoogleAuthUiClient
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.ui.navigation.AppNavGraph
import com.example.eventapp.ui.theme.EventAppTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val googleAuthUiClient = GoogleAuthUiClient(
            context = this,
            webClientId = getString(R.string.default_web_client_id)
        )
        setContent {
            EventAppTheme {
                var user by remember { mutableStateOf<UserProfile?>(null) }
                AppNavGraph(
                    googleAuthUiClient = googleAuthUiClient,
                    currentUser = user,
                    onUserChanged = { user = it }
                )
            }
        }
    }
}