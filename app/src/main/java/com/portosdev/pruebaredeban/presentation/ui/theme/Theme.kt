package com.portosdev.pruebaredeban.presentation.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Mapeo de la paleta para el tema Claro (El predominante en el mockup)
private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = White,
    primaryContainer = BlueSecondary,

    background = Gray50,
    onBackground = Gray900,

    surface = White,
    onSurface = Gray900,
    surfaceVariant = Gray100,
    onSurfaceVariant = Gray500,

    error = ErrorRedText,
    onError = White,
    errorContainer = ErrorRedBg,
    onErrorContainer = ErrorRedText
)

// Mapeo básico para tema oscuro (opcional, pero buena práctica)
private val DarkColorScheme = darkColorScheme(
    primary = BlueSecondary,
    onPrimary = Gray900,
    background = Gray900,
    onBackground = Gray50,
    surface = Gray700,
    onSurface = White
)

@Composable
fun PruebaRedebanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color es true por defecto en Android 12+, pero para una app
    // de marca (bancaria/POS) a veces se prefiere forzar los colores de la marca.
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

    // Configuración para la barra de estado superior (Notch area)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // Puedes hacer la barra de estado del mismo color que el header (BluePrimary)
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        // typography = Typography, // Asegúrate de tener tu Type.kt configurado
        content = content
    )
}