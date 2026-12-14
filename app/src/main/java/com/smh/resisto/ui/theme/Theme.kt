package com.smh.resisto.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ResistoDarkColors = darkColorScheme(
    primary = Color(0xFF69D4C2),
    onPrimary = Color(0xFF062F2A),
    secondary = Color(0xFF9AB7FF),
    background = Color(0xFF0B1116),
    surface = Color(0xFF111A21),
    surfaceContainer = Color(0xFF17232B),
    onBackground = Color(0xFFE7EEF2),
    onSurface = Color(0xFFE7EEF2),
    onSurfaceVariant = Color(0xFFA5B4BE),
    secondaryContainer = Color(0xFF24364A),
    onSecondaryContainer = Color(0xFFDCE8FF)
)

private val ResistoLightColors = lightColorScheme(
    primary = Color(0xFF087F72),
    onPrimary = Color.White,
    secondary = Color(0xFF365C9B),
    background = Color(0xFFF4F7F8),
    surface = Color.White,
    surfaceContainer = Color(0xFFEAF0F2),
    onBackground = Color(0xFF17232B),
    onSurface = Color(0xFF17232B),
    onSurfaceVariant = Color(0xFF52636D),
    secondaryContainer = Color(0xFFDCE8F7),
    onSecondaryContainer = Color(0xFF1B3558)
)

@Composable
fun ResistoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) ResistoDarkColors else ResistoLightColors,
        content = content
    )
}
