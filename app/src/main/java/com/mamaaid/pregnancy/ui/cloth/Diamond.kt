/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.cloth

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt

/**
 * The app's checkbox: a diamond that is woven, with a tick in the middle, when something is done.
 *
 * It only draws. The row around it handles taps and tells screen readers whether it is ticked.
 */
@Composable
fun Diamond(
    done: Boolean,
    strip: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    isNext: Boolean = false,
    row: Int = 0,
) {
    val progress by animateFloatAsState(
        targetValue = if (done) 1f else 0f,
        animationSpec = tween(if (done) 520 else 300, easing = LinearOutSlowInEasing),
        label = "weaving",
    )
    Canvas(modifier.size(size)) {
        val cell = IntSize(this.size.width.roundToInt(), this.size.height.roundToInt())
        if (progress < 1f) drawWaiting(IntOffset.Zero, cell, isNext)
        drawWoven(IntOffset.Zero, cell, strip, row, progress, Weave.Mark.TICK)
    }
}
