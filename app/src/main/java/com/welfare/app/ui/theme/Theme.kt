package com.welfare.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

private val LightColors = lightColorScheme(
    primary = Teal40,
    secondary = Sand40,
    background = Surface,
    surface = Surface,
    onSurface = OnSurface,
    outline = OutlineLight
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    background = DarkBg,
    surface = DarkSurface,
    onSurface = DarkOn
)

/** Lets users force light or dark from settings; null means follow system. */
val LocalThemePreference = compositionLocalOf<Boolean?> { null }

@Composable
fun WelfareTheme(content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val pref = LocalThemePreference.current
    val dark = pref ?: systemDark
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
