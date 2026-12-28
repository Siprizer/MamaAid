/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.beads

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Rolls a little too far and settles back. */
private val RollIn = Easing { t ->
    val left = t - 1f
    1f + 2.5f * left * left * left + 1.5f * left * left
}

/**
 * The app's checkbox: an empty place on a string. A bead rolls in from the edge when it is ticked,
 * and rolls out again when it is not.
 *
 * It only draws. The row around it handles taps and tells screen readers whether it is ticked.
 * [turn] is its place among beads that are ticked together, so that they follow one another.
 */
@Composable
fun BeadTick(
    done: Boolean,
    glass: Glass,
    bead: Dp,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
    isNext: Boolean = false,
    turn: Int = 0,
) {
    val progress by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (done) 460 else 240,
            delayMillis = turn * 55,
            easing = if (done) RollIn else FastOutLinearInEasing,
        ),
        label = "bead",
    )
    // The tick is written once the bead has almost stopped.
    val written by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = if (done) tween(180, delayMillis = turn * 55 + 250) else tween(60),
        label = "tick",
    )
    val ring = if (isNext) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline
    val page = MaterialTheme.colorScheme.background

    Canvas(modifier.size(width, height).clipToBounds()) {
        val across = bead.toPx()
        val place = Offset(size.width / 2, size.height / 2)
        if (progress < 1f) {
            val line = (if (isNext) 4.dp else 2.5.dp).toPx()
            drawCircle(page, radius = across / 2, center = place)
            drawCircle(ring, radius = (across - line) / 2, center = place, style = Stroke(line))
        }
        if (progress > 0f) {
            val at = Offset(place.x - (place.x + across) * (1f - progress), place.y)
            drawBead(at, along = across * 0.92f, across = across, angle = 90f, glass = glass)
            drawTick(at, across, written, glass)
        }
    }
}

private fun DrawScope.drawTick(center: Offset, bead: Float, written: Float, glass: Glass) {
    if (written <= 0f) return
    val whole = Path().apply {
        moveTo(center.x - bead * 0.19f, center.y + bead * 0.01f)
        lineTo(center.x - bead * 0.05f, center.y + bead * 0.15f)
        lineTo(center.x + bead * 0.19f, center.y - bead * 0.13f)
    }
    val part = if (written >= 1f) {
        whole
    } else {
        val measure = PathMeasure().apply { setPath(whole, false) }
        Path().also { measure.getSegment(0f, measure.length * written, it, true) }
    }
    drawPath(part, glass.mark, style = Stroke(bead * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
