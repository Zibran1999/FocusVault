package com.zibran.focusvault.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.systemuicontroller.rememberSystemUiController

/**
 * FocusVault Theme - Material3
 * Supports: dynamic colors (Android 12+) with fallback to our custom palettes
 */

private val LightColorScheme = lightColorScheme(
    primary = FocusTeal,
    onPrimary = Color.White,
    primaryContainer = FocusTealDark,
    secondary = VaultNavyVariant,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    tertiary = SoftAmber
)

private val DarkColorScheme = darkColorScheme(
    primary = FocusTeal,
    onPrimary = Color.White,
    primaryContainer = FocusTealDark,
    secondary = VaultNavy,
    onSecondary = Color.White,
    background = VaultChamber,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    tertiary = SoftAmber
)

@Composable
fun FocusVaultTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        useDarkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Modern system bar control (no deprecated API)
    val systemUiController = rememberSystemUiController()
    val useLightIcons = !useDarkTheme

    SideEffect {
        systemUiController.setStatusBarColor(
            color = Color.Transparent,
            darkIcons = useLightIcons
        )
        systemUiController.setNavigationBarColor(
            color = colorScheme.background,
            darkIcons = useLightIcons
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FocusVaultTypography,
        shapes = FocusVaultShapes,
        content = content
    )
}

