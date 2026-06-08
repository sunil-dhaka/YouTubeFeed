package com.example.youtubefeed.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

private val Teal700 = Color(0xFF00696D)
private val Teal500 = Color(0xFF00838A)
private val Teal300 = Color(0xFF4CD9DF)
// Softened from a neon cyan to a calm, pale teal — selected states and avatars should rest, not shout.
private val TealContainerLight = Color(0xFFBEE7E8)
private val TealContainerDark = Color(0xFF004F52)

private val SecondaryLight = Color(0xFF4A6364)
private val SecondaryDark = Color(0xFFB0CCCD)
private val SecondaryContainerLight = Color(0xFFCCE8E9)
private val SecondaryContainerDark = Color(0xFF324B4C)

private val Amber500 = Color(0xFF7E5700)
private val Amber300 = Color(0xFFFBBA4A)
private val AmberContainerLight = Color(0xFFFFDEA8)
private val AmberContainerDark = Color(0xFF5F4100)

val LightColors = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = Color(0xFF002021),
    secondary = SecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainerLight,
    onSecondaryContainer = Color(0xFF051F20),
    tertiary = Amber500,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = Color(0xFF281800),
    background = Color(0xFFFAFDFC),
    onBackground = Color(0xFF191C1C),
    surface = Color(0xFFFAFDFC),
    onSurface = Color(0xFF191C1C),
    surfaceVariant = Color(0xFFDAE5E5),
    onSurfaceVariant = Color(0xFF3F4949),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F5F4),
    surfaceContainer = Color(0xFFECEFEE),
    surfaceContainerHigh = Color(0xFFE6E9E8),
    surfaceContainerHighest = Color(0xFFE0E3E2),
    outline = Color(0xFF6F7979),
    outlineVariant = Color(0xFFBEC8C8),
    error = Amber500,
    onError = Color.White,
    errorContainer = AmberContainerLight,
    onErrorContainer = Color(0xFF281800),
)

val DarkColors = darkColorScheme(
    primary = Teal300,
    onPrimary = Color(0xFF003739),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = Color(0xFF6FF6FB),
    secondary = SecondaryDark,
    onSecondary = Color(0xFF1B3536),
    secondaryContainer = SecondaryContainerDark,
    onSecondaryContainer = Color(0xFFCCE8E9),
    tertiary = Amber300,
    onTertiary = Color(0xFF422C00),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = Color(0xFFFFDEA8),
    background = Color.Black,
    onBackground = Color(0xFFE0E3E2),
    surface = Color.Black,
    onSurface = Color(0xFFE0E3E2),
    surfaceVariant = Color(0xFF3F4949),
    onSurfaceVariant = Color(0xFFBEC8C8),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E1414),
    surfaceContainer = Color(0xFF141A1A),
    surfaceContainerHigh = Color(0xFF1E2424),
    surfaceContainerHighest = Color(0xFF282E2E),
    outline = Color(0xFF899393),
    outlineVariant = Color(0xFF3F4949),
    error = Amber300,
    onError = Color(0xFF422C00),
    errorContainer = AmberContainerDark,
    onErrorContainer = Color(0xFFFFDEA8),
)
