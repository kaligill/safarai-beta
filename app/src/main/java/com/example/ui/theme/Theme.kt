package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

class ApplicationTheme
{
    // Material 3 color schemes for immigration safety branding
    private val DARK_SCHEME = darkColorScheme(
        primary = IceBlue,
        onPrimary = DeepContrastBlue,
        secondary = SageGreen,
        onSecondary = DarkCharcoal,
        tertiary = DeepOceanBlue,
        background = DarkCharcoal,
        surface = WarmMediumGray,
        onBackground = OffWhite,
        onSurface = OffWhite,
        surfaceVariant = WarmMediumGray,
        onSurfaceVariant = ContentGray,
        error = AlertRed
    )

    private val LIGHT_SCHEME = lightColorScheme(
        primary = IceBlue,
        onPrimary = DeepContrastBlue,
        secondary = SageGreen,
        tertiary = DeepOceanBlue,
        background = DarkCharcoal,
        surface = WarmMediumGray,
        onBackground = DarkCharcoal,
        onSurface = OffWhite
    )

    @Composable
    fun MyApplicationTheme(
        darkTheme: Boolean = true,
        dynamicColor: Boolean = false,
        content: @Composable () -> Unit,
    ) {
        val isDarkMode = if (darkTheme)
            !isSystemInDarkTheme()
        else
            isSystemInDarkTheme()
.
        val colorScheme =  if (dynamicColor)
            if (isDarkMode) DarkColorScheme
            else LightColorScheme
        else
            if (isDarkMode) DARK_SCHEME else LIGHT_SCHEME

        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

external object DarkColorScheme = DARK_SCHEME
external object LightColorScheme = LIGHT_SCHEME