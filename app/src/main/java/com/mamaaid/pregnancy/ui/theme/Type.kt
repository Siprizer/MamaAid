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
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.mamaaid.pregnancy.R

/** Heavy and rounded, like a hand-painted shop sign. For headings and numbers only. */
private val Paytone = FontFamily(Font(R.font.paytone_one, FontWeight.Normal))

/** Drawn for people with low vision: letters that are easily confused look clearly different. */
private val Atkinson = FontFamily(
    Font(R.font.atkinson_regular, FontWeight.Normal),
    Font(R.font.atkinson_semibold, FontWeight.SemiBold),
)

private fun sign(size: Int, line: Int) =
    TextStyle(
        fontFamily = Paytone,
        fontWeight = FontWeight.Normal,
        fontSize = size.sp,
        lineHeight = line.sp,
        // The font leaves a lot of air above its capitals. This keeps each line as tall as it says.
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    )

private fun text(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
    TextStyle(fontFamily = Atkinson, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp)

internal val AppTypography = Typography(
    displayLarge = sign(116, 104),
    displayMedium = sign(84, 80),
    displaySmall = sign(40, 44),
    headlineLarge = sign(31, 35),
    headlineMedium = sign(27, 31),
    headlineSmall = sign(24, 29),
    titleLarge = sign(21, 26),
    titleMedium = sign(19, 25),
    titleSmall = text(18, 24, FontWeight.SemiBold),
    bodyLarge = text(19, 27),
    bodyMedium = text(17, 25),
    bodySmall = text(15, 20),
    labelLarge = sign(18, 22),
    labelMedium = text(16, 20, FontWeight.SemiBold),
    labelSmall = text(13, 16, FontWeight.SemiBold),
)
