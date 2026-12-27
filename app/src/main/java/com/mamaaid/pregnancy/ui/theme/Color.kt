/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/*
 * The app's own blue, pink and yellow, deepened until text on them is easy to read in sunlight.
 * Every text and background pair below has a contrast of at least 4.5 to 1.
 */
internal val LightColors = lightColorScheme(
    primary = Color(0xFF0B5C8A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8ECFA),
    onPrimaryContainer = Color(0xFF06304A),
    secondary = Color(0xFF96305A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBD9E1),
    onSecondaryContainer = Color(0xFF4A1026),
    tertiary = Color(0xFF7A5000),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE2A1),
    onTertiaryContainer = Color(0xFF3A2600),
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFFCE0DC),
    onErrorContainer = Color(0xFF5C0F0A),
    background = Color.White,
    onBackground = Color(0xFF16222B),
    surface = Color.White,
    onSurface = Color(0xFF16222B),
    surfaceVariant = Color(0xFFEAF1F7),
    onSurfaceVariant = Color(0xFF47555F),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF6F9FC),
    surfaceContainer = Color(0xFFF1F6FA),
    surfaceContainerHigh = Color(0xFFEAF1F7),
    surfaceContainerHighest = Color(0xFFE2EBF3),
    outline = Color(0xFF6B7A85),
    outlineVariant = Color(0xFFD3DDE5),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFF8FCBF3),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF0B4668),
    onPrimaryContainer = Color(0xFFD8ECFA),
    secondary = Color(0xFFF5B3C4),
    onSecondary = Color(0xFF551231),
    secondaryContainer = Color(0xFF5C2238),
    onSecondaryContainer = Color(0xFFFFD9E2),
    tertiary = Color(0xFFF5C765),
    onTertiary = Color(0xFF402D00),
    tertiaryContainer = Color(0xFF5A4000),
    onTertiaryContainer = Color(0xFFFFE2A1),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7E1C17),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1A22),
    onBackground = Color(0xFFE6EEF4),
    surface = Color(0xFF0E1A22),
    onSurface = Color(0xFFE6EEF4),
    surfaceVariant = Color(0xFF1D2D39),
    onSurfaceVariant = Color(0xFFB3C1CC),
    surfaceContainerLowest = Color(0xFF0A141B),
    surfaceContainerLow = Color(0xFF13212B),
    surfaceContainer = Color(0xFF172630),
    surfaceContainerHigh = Color(0xFF1D2D39),
    surfaceContainerHighest = Color(0xFF263845),
    outline = Color(0xFF8595A1),
    outlineVariant = Color(0xFF34444F),
)

/** The threads of the wrap in the home photo. They are the same in light and dark. */
object Cloth {
    val base = Color(0xFF1A1512)
    val white = Color(0xFFFFFFFF)
    val blue = Color(0xFF3FA9DD)
    val gold = Color(0xFFF4B62E)
    val pink = Color(0xFFF7A8B8)
    val loose = Color(0xFF6A5F57)
}
