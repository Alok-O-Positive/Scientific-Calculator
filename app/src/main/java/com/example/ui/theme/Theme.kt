package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF00315B),
    primaryContainer = Color(0xFF004881),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = Color(0xFFF2B8B5),
    onSecondary = Color(0xFF601410),
    background = BentoDarkBackground,
    onBackground = Color(0xFFE6E1E5),
    surface = BentoDarkSurface,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = BentoDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = BentoDarkOutline
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimaryBlue,
    onPrimary = BentoOnPrimaryBlue,
    primaryContainer = BentoLavenderCard,
    onPrimaryContainer = BentoLavenderText,
    secondary = BentoPurple,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = BentoRoseCard,
    onSecondaryContainer = BentoRoseText,
    background = BentoBackground,
    onBackground = BentoOnSurfaceDark,
    surface = Color(0xFFFFFFFF),
    onSurface = BentoOnSurfaceDark,
    surfaceVariant = BentoSurface,
    onSurfaceVariant = BentoOnSurfaceMedium,
    outline = BentoOutline
)

@Composable
fun SciCalcTheme(
    darkTheme: Boolean = false, // Warm Bento Grid light theme by default as specified in design
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

