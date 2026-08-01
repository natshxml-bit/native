package com.tsukinest.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TsukiPrimary = Color(0xFFE11D48) // rose-600, matches web's default accent
private val TsukiBackground = Color(0xFF0A0A0A)
private val TsukiSurface = Color(0xFF141414)

private val DarkColors = darkColorScheme(
    primary = TsukiPrimary,
    secondary = TsukiPrimary,
    background = TsukiBackground,
    surface = TsukiSurface,
    onBackground = Color(0xFFD4D4D4),
    onSurface = Color(0xFFD4D4D4)
)

@Composable
fun TsukiNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
