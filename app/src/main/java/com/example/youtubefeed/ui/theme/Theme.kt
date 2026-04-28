package com.example.youtubefeed.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun YouTubeFeedTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}

object AppShape {
    val cardCorner = 16
    val sheetCorner = 28
}

@Composable
@ReadOnlyComposable
fun isAppDark(): Boolean = MaterialTheme.colorScheme.background.red < 0.1f
