package com.grameenlight.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DeepBlue = Color(0xFF0B3A67)
val VillageGreen = Color(0xFF1B8A5A)
val SunYellow = Color(0xFFF8C537)
val IssueRed = Color(0xFFD83A34)
val Mist = Color(0xFFEAF4F4)

private val LightColors = lightColorScheme(
    primary = DeepBlue,
    secondary = VillageGreen,
    tertiary = SunYellow,
    error = IssueRed,
    background = Color(0xFFF7FAFC),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FC7FF),
    secondary = Color(0xFF83D9AC),
    tertiary = SunYellow,
    error = Color(0xFFFF9A94),
    background = Color(0xFF071723),
    surface = Color(0xFF102231)
)

@Composable
fun GrameenLightTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors: ColorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}
