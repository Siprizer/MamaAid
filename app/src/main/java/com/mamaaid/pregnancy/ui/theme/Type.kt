/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mamaaid.pregnancy.R

/*
 * Each weight is its own file. Version 1 used one variable font for every weight, and Android
 * drew all of them at the thinnest setting.
 */
private val Quicksand = FontFamily(
    Font(R.font.quicksand_semibold, FontWeight.SemiBold),
    Font(R.font.quicksand_bold, FontWeight.Bold),
)

/** Drawn for people with low vision: letters that are easily confused look clearly different. */
private val Atkinson = FontFamily(
    Font(R.font.atkinson_regular, FontWeight.Normal),
    Font(R.font.atkinson_semibold, FontWeight.SemiBold),
)

private fun heading(size: Int, line: Int, weight: FontWeight = FontWeight.Bold) =
    TextStyle(fontFamily = Quicksand, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

private fun body(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Atkinson, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

internal val AppTypography = Typography(
    displayLarge = heading(76, 76),
    displayMedium = heading(44, 50),
    displaySmall = heading(34, 40),
    headlineLarge = heading(30, 36),
    headlineMedium = heading(26, 32),
    headlineSmall = heading(22, 28),
    titleLarge = heading(20, 26),
    titleMedium = heading(18, 24),
    titleSmall = heading(16, 22),
    bodyLarge = body(17, 25),
    bodyMedium = body(16, 23),
    bodySmall = body(14, 20),
    labelLarge = heading(16, 22),
    labelMedium = heading(14, 18),
    labelSmall = heading(12, 16),
)
