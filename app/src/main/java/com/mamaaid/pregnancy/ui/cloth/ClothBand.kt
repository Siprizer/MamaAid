/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.cloth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.ui.components.LocalArrived
import com.mamaaid.pregnancy.ui.theme.Thread
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first

private val Settle = CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f)

/** Each strip starts a little after the one before it, so the cloth unrolls across the screen. */
private const val STRIP_DELAY = 75
private const val DIAMOND_DELAY = 95
private const val DIAMOND_TIME = 360

/** A breath between the page arriving and the first stitch. */
private const val PAGE_DELAY = 60

/**
 * A full-width piece of cloth where every diamond stands for one thing: a week, or a vaccine.
 *
 * Diamonds are numbered down the first strip, then down the next. When [woven] changes, only the
 * diamonds that changed are woven or unpicked. The first time it is shown, all of it is woven.
 */
@Composable
fun ClothBand(
    woven: Set<Int>,
    strips: Int,
    rows: Int,
    next: Int?,
    description: String,
    modifier: Modifier = Modifier,
) {
    // What was on the loom last time this was on the screen, kept while other pages are open
    var before by rememberSaveable { mutableStateOf(IntArray(0)) }
    var after by remember { mutableStateOf(before) }
    val clock = remember { Animatable(0f) }
    val arrived = LocalArrived.current

    LaunchedEffect(woven) {
        val target = woven.toIntArray()
        if (target.toSet() == after.toSet()) return@LaunchedEffect
        clock.snapTo(0f)
        after = target
        // Weaving behind another page, or while this one slides, would be missed.
        snapshotFlow { arrived() }.first { it }
        val changed = (target.toSet() - before.toSet()) + (before.toSet() - target.toSet())
        val end = PAGE_DELAY + (changed.maxOfOrNull { delayOf(it, rows, changed) } ?: 0) + DIAMOND_TIME
        clock.animateTo(end.toFloat(), tween(end, easing = LinearEasing))
        before = target
        clock.snapTo(0f)
    }

    Box(
        modifier
            .fillMaxWidth()
            .background(Thread.ground)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .aspectRatio(strips / rows.toFloat()),
        ) {
            val from = before.toSet()
            val to = after.toSet()
            val changed = (to - from) + (from - to)
            val time = clock.value - PAGE_DELAY
            for (strip in 0 until strips) {
                val left = (size.width * strip / strips).roundToInt()
                val right = (size.width * (strip + 1) / strips).roundToInt()
                for (row in 0 until rows) {
                    val top = (size.height * row / rows).roundToInt()
                    val bottom = (size.height * (row + 1) / rows).roundToInt()
                    val index = strip * rows + row
                    val at = IntOffset(left, top)
                    val cell = IntSize(right - left, bottom - top)
                    val moved = if (index in changed) {
                        Settle.transform(((time - delayOf(index, rows, changed)) / DIAMOND_TIME).coerceIn(0f, 1f))
                    } else {
                        1f
                    }
                    val progress = when {
                        index in to -> if (index in from) 1f else moved
                        index in from -> 1f - moved
                        else -> 0f
                    }
                    if (progress < 1f) drawWaiting(at, cell, isNext = index == next)
                    drawWoven(at, cell, strip, row, progress)
                }
            }
        }
    }
}

/** Counted from the first diamond that changes, so a single tick never has to wait. */
private fun delayOf(index: Int, rows: Int, changed: Set<Int>): Int {
    val firstStrip = changed.minOf { it / rows }
    val firstRow = if (changed.size > rows) 0 else changed.minOf { it % rows }
    return (index / rows - firstStrip) * STRIP_DELAY + max(0, index % rows - firstRow) * DIAMOND_DELAY
}
