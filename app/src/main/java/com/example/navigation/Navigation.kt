package com.example.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.FakeJobCheckerScreen
import com.example.ui.screens.CvAnalyzerScreen
import com.example.ui.screens.JobFeedScreen
import com.example.ui.screens.SavedReportsScreen
import com.example.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavigation() {
    val navController: NavHostController = rememberNavController()
    val coroutineScope = rememberCoroutineScope()

    // Simple navigation state management
    var currentScreen by remember { mutableStateOf<Screens>(Screens.Splash) }

    NavHost(
        navController = navController,
        startDestination = Screens.Splash.name
    ) {
        composable(Screens.Splash.name) {
            currentScreen = Screens.Splash
            SplashScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.Onboarding.name) {
            currentScreen = Screens.Onboarding
            OnboardingScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.Home.name) {
            currentScreen = Screens.Home
            HomeScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.FakeJobChecker.name) {
            currentScreen = Screens.FakeJobChecker
            FakeJobCheckerScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.CvAnalyzer.name) {
            currentScreen = Screens.CvAnalyzer
            CvAnalyzerScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.JobFeed.name) {
            currentScreen = Screens.JobFeed
            JobFeedScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.SavedReports.name) {
            currentScreen = Screens.SavedReports
            SavedReportsScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }

        composable(Screens.Settings.name) {
            currentScreen = Screens.Settings
            SettingsScreen(
                onNavigate = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name)
                }
            )
        }
    }
}

enum class Screens {
    Splash,
    Onboarding,
    Home,
    FakeJobChecker,
    CvAnalyzer,
    JobFeed,
    SavedReports,
    Settings
}