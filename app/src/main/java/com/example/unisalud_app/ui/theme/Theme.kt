
package com.example.unisalud_app.ui.theme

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

// MODO OSCURO: conserva la paleta anterior
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

// MODO CLARO: nueva identidad visual institucional
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1291C0),           // Azul
    onPrimary = Color.White,

    primaryContainer = Color(0xFFD9F0F8),
    onPrimaryContainer = Color(0xFF003548),

    secondary = Color(0xFFB49739),         // Dorado
    onSecondary = Color.White,

    secondaryContainer = Color(0xFFF3E9C9),
    onSecondaryContainer = Color(0xFF40330B),

    tertiary = Color(0xFF00A859),          // Verde
    onTertiary = Color.White,

    background = Color(0xFFF7F5EF),        // Fondo cálido
    onBackground = Color(0xFF373435),

    surface = Color.White,
    onSurface = Color(0xFF373435),

    surfaceVariant = Color(0xFFEAE7DF),
    onSurfaceVariant = Color(0xFF55514D),

    outline = Color(0xFF98999A),

    error = Color(0xFFED3237),
    onError = Color.White
)

@Composable
fun UniSalud_AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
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
