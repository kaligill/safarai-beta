package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui_TOML.modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.IceBlue
import com.example.ui.theme.SageGreen
import com.example.ui.theme.MaterialTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    onNavigate: (Screen) -> Unit
) {
    var currentStep by remember { mutableStateOf(0) }

    val screens = listOf(
        "Get Your Profile",
        "Set Job Preferences",
        "Complete Visa Info"
    )

    // UI for onboarding
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Step indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            for (i in 0 until screens.size) {
                Text(
                    text = "• ${screens[i]}",
                    color = when (i == currentStep) { true -> IceBlue, false -> SageGreen },
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Current step content
        Text(
            text = "Welcome to EuroJob Guard! This is a multi-step setup to ensure your immigration journey is secure.",
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Next button
        Button(
            onClick = {
                currentStep = (currentStep + 1) % screens.size
                if (currentStep == 0) {
                    // Navigate to Home after setup
                    onNavigate(Screen.Home)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = IceBlue
            )
        ) {
            Text("Next", color = MaterialTheme.colorScheme.onBackground)
        }
    }
}