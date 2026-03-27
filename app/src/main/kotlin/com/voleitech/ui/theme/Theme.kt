package com.voleitech.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CourtBlueLight,
    onPrimary = DarkBackground,
    primaryContainer = CourtBlueDark,
    onPrimaryContainer = CourtBlueLight,
    secondary = LineOrange,
    onSecondary = DarkBackground,
    secondaryContainer = LineOrangeDark,
    onSecondaryContainer = LineOrangeLight,
    background = DarkBackground,
    onBackground = LightBackground,
    surface = DarkSurface,
    onSurface = LightBackground,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = LightBackground
)

private val LightColorScheme = lightColorScheme(
    primary = CourtBlue,
    onPrimary = LightSurface,
    primaryContainer = CourtBlueLight,
    onPrimaryContainer = CourtBlueDark,
    secondary = LineOrangeDark,
    onSecondary = LightSurface,
    secondaryContainer = LineOrangeLight,
    onSecondaryContainer = LineOrangeDark,
    background = LightBackground,
    onBackground = DarkBackground,
    surface = LightSurface,
    onSurface = DarkBackground,
    surfaceVariant = LightBackground,
    onSurfaceVariant = DarkSurfaceVariant
)

@Composable
fun VoleiTechTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
        typography = VoleiTechTypography,
        content = content
    )
}
