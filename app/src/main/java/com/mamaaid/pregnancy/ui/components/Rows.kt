/*
 * Copyright 2025 Clarke K.
 * Licensed under the Apache License, Version 2.0. See the LICENSE file.
 */
package com.mamaaid.pregnancy.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mamaaid.pregnancy.ui.cloth.Weave
import com.mamaaid.pregnancy.ui.theme.Thread
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** The strip of cloth down the left side of every list of things to tick. */
val RailWidth = 72.dp

/**
 * One row beside the rail. Rows are stacked with no gaps, so their diamonds hang from one thread.
 */
@Composable
fun RailRow(
    strip: Int,
    modifier: Modifier = Modifier,
    rail: @Composable () -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    val thread = Weave.STRIPS[strip.mod(Weave.STRIPS.size)]
    Row(
        modifier
            .fillMaxWidth()
            .drawBehind {
                val width = RailWidth.toPx()
                drawRect(Thread.ground, size = Size(width, size.height))
                val line = 1.5.dp.toPx()
                for (side in listOf(-3.dp, 1.5.dp)) {
                    drawRect(
                        thread.copy(alpha = 0.55f),
                        topLeft = Offset(width / 2 + side.toPx(), 0f),
                        size = Size(line, size.height),
                    )
                }
            },
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.width(RailWidth), contentAlignment = Alignment.TopCenter) { rail() }
        content()
    }
}

/**
 * Unrolls a part of the page under the row that was tapped, and rolls it up again.
 *
 * If it opens past the bottom of the screen, the page moves up with it.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Unfold(open: Boolean, content: @Composable () -> Unit) {
    val requester = remember { BringIntoViewRequester() }
    var size by remember { mutableStateOf(IntSize.Zero) }
    var wasOpen by remember { mutableStateOf(open) }
    val rowAbove = with(LocalDensity.current) { 72.dp.toPx() }
    LaunchedEffect(open) {
        if (open && !wasOpen) {
            snapshotFlow { size }.first { it.height > 0 }
            val row = Rect(0f, -rowAbove, size.width.toFloat(), size.height.toFloat())
            requester.bringIntoView(row)
            // At the end of a page there is no room to move until it has unrolled.
            delay(260)
            requester.bringIntoView(row)
        }
        wasOpen = open
    }
    AnimatedVisibility(
        visible = open,
        enter = expandVertically(spring(Spring.DampingRatioNoBouncy, 480f), expandFrom = Alignment.Top),
        exit = shrinkVertically(spring(Spring.DampingRatioNoBouncy, 620f), shrinkTowards = Alignment.Top),
    ) {
        Box(Modifier.bringIntoViewRequester(requester).onSizeChanged { size = it }) { content() }
    }
}

/** A plus that turns into a minus. */
@Composable
fun PlusMinus(open: Boolean, modifier: Modifier = Modifier) {
    val turn by animateFloatAsState(if (open) 1f else 0f, spring(0.62f, 480f), label = "plus")
    val color = LocalContentColor.current
    Canvas(modifier.size(18.dp)) {
        val bar = 4.dp.toPx()
        val middle = (size.height - bar) / 2
        drawRect(color, topLeft = Offset(0f, middle), size = Size(size.width, bar))
        // The upright bar swings down to lie on the other one
        rotate(90f - 90f * turn) {
            drawRect(color, topLeft = Offset(0f, middle), size = Size(size.width, bar))
        }
    }
}

/** A number that rolls up when it grows and down when it shrinks. */
@Composable
fun RollingNumber(value: Int, style: TextStyle, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = value,
        transitionSpec = {
            val up = if (targetState > initialState) 1 else -1
            slideInVertically(spring(0.75f, 420f)) { it * up }
                .togetherWith(slideOutVertically(spring(0.75f, 420f)) { -it * up })
                .using(SizeTransform(clip = true))
        },
        label = "count",
        modifier = modifier,
    ) { BigNumber("$it", style) }
}

/** The height of the digits in the heading font, as a part of the font size. */
private const val DIGIT_HEIGHT = 0.71f

/**
 * Digits with none of the space that a font keeps above and below them.
 *
 * Android adds that space back whatever the line height is, and at this size it is bigger than the
 * gaps in the layout.
 */
@Composable
fun BigNumber(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    Text(
        text,
        style = style,
        maxLines = 1,
        softWrap = false,
        modifier = modifier.layout { measurable, constraints ->
            val content = measurable.measure(constraints)
            val baseline = content[FirstBaseline]
            val digits = (style.fontSize.toPx() * DIGIT_HEIGHT).roundToInt()
            // Round digits reach a little past the flat ones
            val overshoot = (digits * 0.03f).roundToInt()
            layout(content.width, digits + overshoot * 2) {
                content.place(0, digits + overshoot - baseline)
            }
        },
    )
}
