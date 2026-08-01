package com.tsukinest.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TsukiPrimary = Color(0xFFE85D9C)
private val TsukiBackground = Color(0xFF0B0B0F)
private val TsukiSurface = Color(0xFF16161D)

private val DarkColors = darkColorScheme(
    primary = TsukiPrimary,
    secondary = TsukiPrimary,
    background = TsukiBackground,
    surface = TsukiSurface,
    onBackground = Color(0xFFEDEDED),
    onSurface = Color(0xFFEDEDED)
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
