package com.example.eventapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.eventapp.auth.GoogleAuthUiClient
import com.example.eventapp.data.model.UserProfile
import com.example.eventapp.data.model.UserRole
import com.example.eventapp.ui.admin.AdminDashboardScreen
import com.example.eventapp.ui.admin.AdminDashboardViewModel
import com.example.eventapp.ui.admin.add.AddEventScreen
import com.example.eventapp.ui.admin.add.AddEventViewModel
import com.example.eventapp.ui.admin.registrations.RegistrationsScreen
import com.example.eventapp.ui.admin.registrations.RegistrationsViewModel
import com.example.eventapp.ui.admin.scan.ScanTicketScreen
import com.example.eventapp.ui.admin.scan.ScanViewModel
import com.example.eventapp.ui.auth.AuthScreen
import com.example.eventapp.ui.auth.AuthViewModel
import com.example.eventapp.ui.eventdetail.EventDetailScreen
import com.example.eventapp.ui.eventdetail.EventDetailViewModel
import com.example.eventapp.ui.home.HomeScreen
import com.example.eventapp.ui.home.HomeViewModel
import com.example.eventapp.ui.ticket.TicketScreen
import com.example.eventapp.ui.ticket.TicketViewModel

@Composable
fun AppNavGraph(
    googleAuthUiClient: GoogleAuthUiClient,
    currentUser: UserProfile?,
    onUserChanged: (UserProfile) -> Unit
) {
    val navController = rememberNavController()
    
    // Always start at AUTH, then navigate to HOME if user is already authenticated
    val startDestination = NavRoutes.AUTH

    // Navigate to HOME if user is authenticated on startup or becomes authenticated
    androidx.compose.runtime.LaunchedEffect(currentUser) {
        if (currentUser != null) {
            val currentRoute = navController.currentDestination?.route
            android.util.Log.d("AppNavGraph", "Current route: $currentRoute, User: ${currentUser.email}")
            if (currentRoute == NavRoutes.AUTH || currentRoute == null) {
                android.util.Log.d("AppNavGraph", "Navigating to HOME for user: ${currentUser.email}")
                try {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.AUTH) { inclusive = true }
                        // Prevent multiple navigation attempts
                        launchSingleTop = true
                    }
                } catch (e: Exception) {
                    android.util.Log.e("AppNavGraph", "Navigation error: ${e.message}", e)
                }
            }
        }
    }

    NavHost(
        navController = navController, 
        startDestination = startDestination
    ) {
        composable(NavRoutes.AUTH) {
            val vm: AuthViewModel = hiltViewModel()
            AuthScreen(
                viewModel = vm,
                googleAuthUiClient = googleAuthUiClient,
                onSignedIn = { profile ->
                    // Update user state first, then navigation will happen via LaunchedEffect
                    onUserChanged(profile)
                }
            )
        }
        composable(NavRoutes.HOME) {
            val vm: HomeViewModel = hiltViewModel()
            val user = currentUser ?: return@composable
            HomeScreen(
                viewModel = vm,
                role = user.role,
                onEventSelected = { eventId ->
                    navController.navigate("${NavRoutes.EVENT_DETAIL}/$eventId")
                },
                onAdminClick = { navController.navigate(NavRoutes.ADMIN) }
            )
        }
        composable(
            route = "${NavRoutes.EVENT_DETAIL}/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
            val vm: EventDetailViewModel = hiltViewModel()
            val user = currentUser ?: return@composable
            EventDetailScreen(
                viewModel = vm,
                eventId = eventId,
                currentUser = user,
                onViewTicket = { navController.navigate("${NavRoutes.TICKET}/$eventId") }
            )
        }
        composable(
            route = "${NavRoutes.TICKET}/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
            val user = currentUser ?: return@composable
            val vm: TicketViewModel = hiltViewModel()
            TicketScreen(viewModel = vm, eventId = eventId, userId = user.uid)
        }
        composable(NavRoutes.ADMIN) {
            val vm: AdminDashboardViewModel = hiltViewModel()
            val user = currentUser ?: return@composable
            if (user.role == UserRole.ADMIN) {
                AdminDashboardScreen(
                    viewModel = vm,
                    onAddEvent = { navController.navigate(NavRoutes.ADD_EVENT) },
                    onRegistrations = { id ->
                        navController.navigate("${NavRoutes.REGISTRATIONS}/$id")
                    },
                    onScan = { navController.navigate(NavRoutes.SCAN) }
                )
            } else {
                // Non-admin users are redirected
                navController.popBackStack()
            }
        }
        composable(NavRoutes.ADD_EVENT) {
            val vm: AddEventViewModel = hiltViewModel()
            val user = currentUser ?: return@composable
            AddEventScreen(
                viewModel = vm,
                adminId = user.uid,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = "${NavRoutes.REGISTRATIONS}/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vm: RegistrationsViewModel = hiltViewModel()
            val eventId = backStackEntry.arguments?.getString("eventId") ?: return@composable
            RegistrationsScreen(viewModel = vm, eventId = eventId)
        }
        composable(NavRoutes.SCAN) {
            val vm: ScanViewModel = hiltViewModel()
            ScanTicketScreen(viewModel = vm)
        }
    }
}
