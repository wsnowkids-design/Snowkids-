package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = WhatsAppGreen,
    onPrimary = Color(0xFF003822),
    primaryContainer = WhatsAppTealDark,
    onPrimaryContainer = Color(0xFFE9EDEF),
    secondary = WhatsAppTealLight,
    onSecondary = Color.White,
    background = ChatBackgroundDark,
    onBackground = TextPrimaryDark,
    surface = TopBarDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF233138),
    onSurfaceVariant = TextSecondaryDark,
    outline = DividerDark
)

private val LightColorScheme = lightColorScheme(
    primary = WhatsAppTeal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCF8C6),
    onPrimaryContainer = Color(0xFF003822),
    secondary = WhatsAppTealLight,
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = TextPrimary,
    surface = Color(0xFFFFFFFF),
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF0F2F5),
    onSurfaceVariant = TextSecondary,
    outline = DividerLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
