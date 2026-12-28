/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.beads

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.ui.components.LocalArrived
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.flow.first

/** Beads follow one another onto the string this far apart, in milliseconds. */
private const val FOLLOW = 42

/** The part of the slide after which a bead has met the one before it, and bounces back a little. */
private const val MEETS = 0.82f

/** How far back it bounces, as a part of its own length. */
private const val BOUNCE = 0.28f

/**
 * A string of beads around a photo, where every bead stands for one thing: a week, or a vaccine.
 *
 * Beads go on at the open end of the string and slide round until they meet the others. When [strung]
 * changes, only the beads that changed move. The first time it is shown, all of them are strung.
 */
@Composable
fun Necklace(
    strung: Set<Int>,
    total: Int,
    next: Int?,
    glass: (Int) -> Glass,
    photo: Painter,
    description: String,
    size: Dp,
    background: Color,
    modifier: Modifier = Modifier,
    dim: Boolean = false,
) {
    // What was on the string last time this was on the screen, kept while other pages are open
    var before by rememberSaveable { mutableStateOf(IntArray(0)) }
    var after by remember { mutableStateOf(before) }
    val clock = remember { Animatable(0f) }
    val arrived = LocalArrived.current

    LaunchedEffect(strung) {
        val target = strung.toIntArray()
        if (target.toSet() == after.toSet()) return@LaunchedEffect
        clock.snapTo(0f)
        after = target
        // Moving behind another page, or while this one slides, would be missed.
        snapshotFlow { arrived() }.first { it }
        val end = Slides(before.toSet(), target.toSet(), total).end
        clock.animateTo(end.toFloat(), tween(end, easing = LinearEasing))
        before = target
        clock.snapTo(0f)
    }

    val slides = remember(before, after, total) { Slides(before.toSet(), after.toSet(), total) }
    val cord = LocalContentColor.current
    Box(modifier.size(size).semantics { contentDescription = description }) {
        Image(
            painter = photo,
            contentDescription = null,
            // The white sky would be too bright in a dark bedroom.
            colorFilter = if (dim) ColorFilter.tint(Color(0xFFC9BFB6), BlendMode.Modulate) else null,
            modifier = Modifier.fillMaxSize().padding(size * 0.1f).clip(CircleShape),
        )
        Canvas(Modifier.fillMaxSize()) {
            val string = StringOfBeads(this, total)
            drawCircle(cord, radius = string.radius, style = Stroke(1.6.dp.toPx()))
            for (place in 0 until total) {
                if (place in slides.to && slides.progress(place, clock.value) >= 1f) continue
                if (place == next) {
                    val line = 2.6.dp.toPx()
                    drawCircle(background, radius = string.bead * 0.43f, center = string.at(place.toFloat()))
                    drawCircle(cord, string.bead * 0.43f, string.at(place.toFloat()), style = Stroke(line))
                } else {
                    drawCircle(cord, radius = 2.4.dp.toPx(), center = string.at(place.toFloat()))
                }
            }
            for (place in slides.all) {
                val where = slides.where(place, clock.value) ?: continue
                drawBead(
                    center = string.at(where.place),
                    along = string.bead * 0.96f,
                    across = string.bead * 1.06f,
                    angle = string.angle(where.place),
                    glass = glass(place),
                    scale = where.scale,
                )
            }
        }
    }
}

/** The round string: where each place on it is. */
private class StringOfBeads(scope: DrawScope, private val total: Int) {
    private val middle = scope.center
    val radius = scope.size.minDimension * 0.455f

    /** Beads touch when there are many. When there are few, they do not grow past a natural size. */
    val bead = min(2 * PI.toFloat() * radius / total, scope.size.minDimension * 0.078f)

    private fun turn(place: Float) = (place + 0.5f) / total * 2 * PI.toFloat() - PI.toFloat() / 2

    fun at(place: Float) = turn(place).let { Offset(middle.x + radius * cos(it), middle.y + radius * sin(it)) }

    fun angle(place: Float) = turn(place) * 180f / PI.toFloat() + 90f
}

private class Where(val place: Float, val scale: Float)

/** Which beads slide on or off, and where each one is at a moment in time. */
private class Slides(private val from: Set<Int>, val to: Set<Int>, private val total: Int) {
    val all = (from + to).sorted()
    private val changed = all.filter { it in from != it in to }
    private val order = changed.withIndex().associate { (turn, place) -> place to turn }

    /** The end of the string, or the next bead that is already there. */
    private fun start(place: Int) = (from intersect to).filter { it > place }.minOrNull() ?: total

    /** A bead with further to go takes a little longer. */
    private fun time(place: Int) = 300 + (start(place) - place) * 13

    val end = (changed.maxOfOrNull { order.getValue(it) * FOLLOW + time(it) } ?: 0).coerceAtLeast(1)

    fun progress(place: Int, clock: Float): Float {
        val turn = order[place] ?: return 1f
        return ((clock - turn * FOLLOW) / time(place)).coerceIn(0f, 1f)
    }

    fun where(place: Int, clock: Float): Where? {
        if (place !in order) return Where(place.toFloat(), 1f)
        val along = progress(place, clock)
        val far = start(place) - 0.5f - place
        // Taken off: the same way back, without the bounce
        if (place in from) return at(place, far, (1f - along) * MEETS)
        return at(place, far, along)
    }

    private fun at(place: Int, far: Float, along: Float): Where? {
        if (along <= 0f) return null
        val slid = (along / MEETS).coerceAtMost(1f)
        // Starts gently and is still moving when it meets the bead before it
        val covered = slid * slid * (1.8f - 0.8f * slid)
        val back = if (along > MEETS) sin((along - MEETS) / (1f - MEETS) * PI.toFloat()) * BOUNCE else 0f
        return Where(place + far * (1f - covered) + back * min(1f, far), (slid / 0.12f).coerceAtMost(1f))
    }
}
