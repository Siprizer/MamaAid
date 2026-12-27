/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.ui.theme.Cloth

/**
 * Progress drawn as a woven wrap, after the one that carries the baby in the home photo.
 *
 * Each diamond is one step: a week of pregnancy, or a vaccine dose. Finished steps are woven in
 * full colour, and the rest are only outlined. The next step is pink.
 */
@Composable
fun ClothProgress(
    done: Int,
    total: Int,
    columns: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    val rows = (total + columns - 1) / columns
    val woven by animateFloatAsState(done.toFloat(), tween(700), label = "woven")

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(Cloth.base)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .semantics { contentDescription = description },
    ) {
        val cell = maxWidth / columns
        // Keeps the band slim on tablets and in landscape.
        val cellHeight = minOf(cell * 0.78f, 34.dp)
        Canvas(Modifier.fillMaxWidth().height(cellHeight * rows)) {
            val w = size.width / columns
            val h = size.height / rows
            for (index in 0 until total) {
                val column = index % columns
                val row = index / columns
                val center = Offset((column + 0.5f) * w, (row + 0.5f) * h)
                when {
                    index < woven -> wovenDiamond(center, w, h, row)
                    index == done -> diamond(center, w * 0.90f, h * 0.90f, Cloth.pink, filled = false, stroke = 3.dp)
                    else -> diamond(center, w * 0.92f, h * 0.92f, Cloth.loose, filled = false)
                }
            }
        }
    }
}

private fun DrawScope.wovenDiamond(center: Offset, w: Float, h: Float, row: Int) {
    val outer = when (row % 3) {
        0 -> Cloth.gold
        1 -> Cloth.blue
        else -> Cloth.white
    }
    diamond(center, w * 0.94f, h * 0.94f, outer, filled = true)
    diamond(center, w * 0.56f, h * 0.56f, Cloth.base, filled = true)
    diamond(center, w * 0.26f, h * 0.26f, outer, filled = true)
}

private fun DrawScope.diamond(
    center: Offset,
    w: Float,
    h: Float,
    color: Color,
    filled: Boolean,
    stroke: Dp = 1.5.dp,
) {
    val path = Path().apply {
        moveTo(center.x, center.y - h / 2)
        lineTo(center.x + w / 2, center.y)
        lineTo(center.x, center.y + h / 2)
        lineTo(center.x - w / 2, center.y)
        close()
    }
    if (filled) drawPath(path, color) else drawPath(path, color, style = Stroke(stroke.toPx()))
}
