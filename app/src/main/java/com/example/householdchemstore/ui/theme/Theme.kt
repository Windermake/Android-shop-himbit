package com.example.householdchemstore.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0A5C63),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB8E3E0),
    onPrimaryContainer = Color(0xFF002022),
    secondary = Color(0xFFFFC857),
    onSecondary = Color(0xFF2A1800),
    secondaryContainer = Color(0xFFFFE8B3),
    background = Color(0xFFF5F7F2),
    surface = Color(0xFFFFFCF7),
    surfaceVariant = Color(0xFFE3ECE7),
    onSurfaceVariant = Color(0xFF425955),
    tertiary = Color(0xFF5B8C42),
    outline = Color(0xFF85A29A)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF72D0D3),
    primaryContainer = Color(0xFF004F56),
    secondary = Color(0xFFFFD166),
    secondaryContainer = Color(0xFF5E4A14),
    tertiary = Color(0xFFA8D78B),
    surfaceVariant = Color(0xFF233330),
    onSurfaceVariant = Color(0xFFBBCDC7)
)

@Composable
fun HouseholdChemStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
