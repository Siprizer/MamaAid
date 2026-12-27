/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** The threads of the wrap in the photo. They never change, in light or dark. */
object Thread {
    val ground = Color(0xFF1A1512)
    val gold = Color(0xFFF5B42C)
    val white = Color(0xFFF4F0E8)
    val teal = Color(0xFF2F9EC4)
    val pink = Color(0xFFF7A9B8)
}

/**
 * Each tab is a field of colour taken from the mother's clothes and the first MamaAid icon.
 * Text on every field has a contrast of at least 5 to 1.
 */
@Immutable
data class Fields(
    val home: Color,
    val mother: Color,
    val child: Color,
    val help: Color,
    val danger: Color,
    val onField: Color,
    val onDanger: Color = Color.White,
)

internal val LightFields = Fields(
    home = Color(0xFFF7BE3B),
    mother = Color(0xFFF7A9B8),
    child = Color(0xFF86CBF1),
    help = Color(0xFFB9D06C),
    danger = Color(0xFFC6261D),
    onField = Thread.ground,
)

/** Deep enough for a dark bedroom. */
internal val DarkFields = Fields(
    home = Color(0xFF3B2A0B),
    mother = Color(0xFF44202A),
    child = Color(0xFF143545),
    help = Color(0xFF2B3611),
    danger = Color(0xFFA81F17),
    onField = Color(0xFFFBF3E6),
)

val LocalFields = staticCompositionLocalOf { LightFields }

internal val LightColors = lightColorScheme(
    primary = Thread.ground,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Thread.ground,
    surface = Color.White,
    onSurface = Thread.ground,
    onSurfaceVariant = Color(0xFF5B524B),
    surfaceContainerHigh = Color.White,
    outlineVariant = Color(0xFFDDD6CF),
    error = Color(0xFFB3211A),
    onError = Color.White,
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFF3ECE3),
    onPrimary = Thread.ground,
    background = Color(0xFF120E0C),
    onBackground = Color(0xFFF3ECE3),
    surface = Color(0xFF120E0C),
    onSurface = Color(0xFFF3ECE3),
    onSurfaceVariant = Color(0xFFC0B5AB),
    surfaceContainerHigh = Color(0xFF241D19),
    outlineVariant = Color(0xFF3D342E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)
