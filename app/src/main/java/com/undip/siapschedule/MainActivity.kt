package com.undip.siapschedule

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.undip.siapschedule.presentation.auth.AuthViewModel
import com.undip.siapschedule.presentation.navigation.NavigationGraph
import com.undip.siapschedule.presentation.navigation.Screen
import com.undip.siapschedule.ui.theme.SiapScheduleTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SiapScheduleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()
                    val navController = rememberNavController()
                    
                    // Determine start destination based on auth status
                    val startDestination = if (isAuthenticated) {
                        Screen.Home.route
                    } else {
                        Screen.Login.route
                    }
                    
                    NavigationGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
