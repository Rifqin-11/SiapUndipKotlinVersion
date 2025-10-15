package com.undip.siapschedule.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.undip.siapschedule.presentation.auth.LoginScreen
import com.undip.siapschedule.presentation.auth.RegisterScreen
import com.undip.siapschedule.presentation.components.BottomNavigationBar
import com.undip.siapschedule.presentation.home.HomeScreen
import com.undip.siapschedule.presentation.schedule.ScheduleScreen
import com.undip.siapschedule.presentation.tasks.TasksScreen
import com.undip.siapschedule.presentation.profile.ProfileScreen

@Composable
fun NavigationGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    // Show bottom bar only on main screens
    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Schedule.route,
        Screen.Tasks.route,
        Screen.Profile.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Auth screens
            composable(Screen.Login.route) {
                LoginScreen(navController = navController)
            }

            composable(Screen.Register.route) {
                RegisterScreen(navController = navController)
            }

            // Main screens
            composable(Screen.Home.route) {
                HomeScreen(navController = navController)
            }

            composable(Screen.Schedule.route) {
                ScheduleScreen(navController = navController)
            }

            composable(Screen.Tasks.route) {
                TasksScreen(navController = navController)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }

            // TODO: Add other screens (QR Scanner, Settings, etc.)
        }
    }
}
