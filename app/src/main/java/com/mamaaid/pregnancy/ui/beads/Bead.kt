/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.beads

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.mamaaid.pregnancy.ui.theme.Night
import kotlin.math.min

/** The three tones that make a flat shape look like a glass bead. */
@Immutable
class Glass private constructor(val color: Color, val shade: Color, val shine: Color, val mark: Color) {
    /** The colours of the necklaces and the headband in the photo. They are the same by day and night. */
    companion object {
        val Cobalt = glass(0xFF2438B4, 0xFF15206A, 0xFFC6CCEE)
        val Red = glass(0xFFD22A1E, 0xFF7C1811, 0xFFF3C6C2)
        val Green = glass(0xFF178A4C, 0xFF0B4F2B, 0xFFBFE3CE)
        val Yellow = glass(0xFFF6C722, 0xFF9A7A0C, 0xFFFFF3C8, Night)
        val White = glass(0xFFF7F3EA, 0xFFAFAA9F, 0xFFFFFFFF, Night)
        val Orange = glass(0xFFE85D1F, 0xFF8C3510, 0xFFFAD6C6)

        private fun glass(color: Long, shade: Long, shine: Long, mark: Color = Color.White) =
            Glass(Color(color), Color(shade), Color(shine), mark)

        private val visits = listOf(Cobalt, Red, Green, Orange, Yellow)

        /** Everything given on one day is one colour, on the necklace and in the list. */
        fun forVisit(index: Int) = visits[index.mod(visits.size)]

        /** Each part of the pregnancy has its own two colours, so she can see where one ends. */
        fun forWeek(week: Int) = when {
            week <= 12 -> if (week % 4 == 0) White else Cobalt
            week <= 27 -> if ((week - 12) % 5 == 0) White else Red
            else -> if ((week - 27) % 4 == 0) Yellow else Green
        }
    }
}

/**
 * One bead. [along] is its length on the string, [across] its width, and [angle] the way the string
 * runs, in degrees. The light always comes from the upper left, however the bead is turned.
 */
fun DrawScope.drawBead(center: Offset, along: Float, across: Float, angle: Float, glass: Glass, scale: Float = 1f) {
    if (scale <= 0f) return
    val long = along * scale
    val wide = across * scale
    val edge = wide * 0.07f
    val lit = Offset(center.x - edge, center.y - edge)
    capsule(center, long, wide, angle, glass.shade)
    capsule(lit, long - edge * 1.6f, wide - edge * 1.6f, angle, glass.color)
    rotate(-40f, Offset(center.x - wide * 0.22f, center.y - wide * 0.24f)) {
        val shine = Size(wide * 0.28f, wide * 0.17f)
        drawOval(
            glass.shine,
            topLeft = Offset(center.x - wide * 0.22f - shine.width / 2, center.y - wide * 0.24f - shine.height / 2),
            size = shine,
        )
    }
}

private fun DrawScope.capsule(center: Offset, long: Float, wide: Float, angle: Float, color: Color) =
    rotate(angle, center) {
        drawRoundRect(
            color,
            topLeft = Offset(center.x - long / 2, center.y - wide / 2),
            size = Size(long, wide),
            cornerRadius = CornerRadius(min(long, wide) * 0.46f),
        )
    }
